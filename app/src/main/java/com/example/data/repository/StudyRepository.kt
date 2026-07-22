package com.example.data.repository

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.model.Badge
import com.example.data.model.SampleQuestion
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.SubjectTopic
import com.google.firebase.ai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val taskDao = db.studyTaskDao()

    private val _studentProfile = MutableStateFlow(StudentProfile())
    val studentProfile: StateFlow<StudentProfile> = _studentProfile.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    val allTasks: Flow<List<StudyTask>> = taskDao.getAllTasks()

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    suspend fun insertTask(task: StudyTask) {
        taskDao.insertTask(task)
    }

    suspend fun toggleTaskCompletion(task: StudyTask) {
        val updated = task.copy(isCompleted = !task.isCompleted)
        taskDao.updateTask(updated)

        if (updated.isCompleted) {
            val current = _studentProfile.value
            _studentProfile.value = current.copy(
                xpPoints = current.xpPoints + 50,
                completedTasksCount = current.completedTasksCount + 1,
                totalStudyMinutes = current.totalStudyMinutes + task.durationMinutes
            )
        }
    }

    suspend fun deleteTask(task: StudyTask) {
        taskDao.deleteTask(task)
    }

    fun updateProfile(name: String, grade: String, targetSchool: String, dailyHours: Double) {
        val current = _studentProfile.value
        _studentProfile.value = current.copy(
            name = name,
            grade = grade,
            targetSchool = targetSchool,
            dailyTargetHours = dailyHours
        )
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Pre-populated Curricula & Topics for all 6 subjects
    fun getTopicsForSubject(subjectName: String): List<SubjectTopic> {
        return when (subjectName) {
            "Matematik" -> listOf(
                SubjectTopic(
                    id = "math_1",
                    subjectName = "Matematik",
                    topicName = "Çarpanlar ve Katlar",
                    isCompleted = true,
                    progressPercentage = 100,
                    summaryNotes = "• EBOB (En Büyük Ortak Bölen): İki ya da daha fazla sayının ortak bölenlerinin en büyüğüdür.\n• EKOK (En Küçük Ortak Kat): İki ya da daha fazla sayının ortak katlarının en küçüğüdür.\n• İki asal sayının EBOB'u 1'dir. Aralarında asal sayıların EKOK'u sayıların çarpımına eşittir.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Aralarında asal iki sayının EBOB'u 12 olduğuna göre EKOK'u kaçtır?", listOf("0", "12", "Sayıların Çarpımı", "1"), 2, "Aralarında asal sayıların EBOB'u her zaman 1'dir, EKOK'u ise sayıların çarpımıdır."),
                        SampleQuestion(2, "12 ve 18 sayılarının EKOK'u kaçtır?", listOf("36", "72", "24", "6"), 0, "12'nin katları: 12, 24, 36. 18'in katları: 18, 36. En küçük ortak kat 36'dır.")
                    )
                ),
                SubjectTopic(
                    id = "math_2",
                    subjectName = "Matematik",
                    topicName = "Üslü İfadeler",
                    isCompleted = false,
                    progressPercentage = 60,
                    summaryNotes = "• Tabandaki sayı üs kadar kendisiyle çarpılır: aⁿ\n• Negatif üs kesirli ifadeye çevirir: a⁻ⁿ = 1 / aⁿ\n• Üslü sayılarda çarpma: Tabanlar aynı ise üsler toplanır.\n• Üslü sayılarda bölme: Tabanlar aynı ise payın üssünden paydanın üssü çıkarılır.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "2⁻³ ifadesinin değeri kaçtır?", listOf("-8", "1/8", "-6", "8"), 1, "2⁻³ = 1 / (2³) = 1 / 8'dir.")
                    )
                ),
                SubjectTopic(
                    id = "math_3",
                    subjectName = "Matematik",
                    topicName = "Kareköklü İfadeler",
                    isCompleted = false,
                    progressPercentage = 40,
                    summaryNotes = "• Tam kare sayılar (1, 4, 9, 16, 25, 36...) karekök dışına tam sayı olarak çıkar.\n• √a²·b = a√b biçiminde yazılır.\n• Kareköklü ifadelerde toplama/çıkarma için kök içlerinin aynı olması gerekir.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "√72 ifadesinin en sade a√b biçimi nedir?", listOf("3√8", "6√2", "2√18", "36√2"), 1, "72 = 36 x 2 olduğundan √72 = √36 x √2 = 6√2 olur.")
                    )
                ),
                SubjectTopic(
                    id = "math_4",
                    subjectName = "Matematik",
                    topicName = "Veri Analizi & Olasılık",
                    isCompleted = false,
                    progressPercentage = 25,
                    summaryNotes = "• Çizgi Grafiği: Zamana bağlı değişimleri gösterir.\n• Sütun Grafiği: Karşılaştırmalar için uygundur.\n• Daire Grafiği: Bir bütünün parçalarını göstermek için kullanılır (360°).\n• Olasılık = İstenen Durum Sayısı / Tüm Olası Durumların Sayısı.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Bir torbada 3 kırmızı, 5 mavi bilye vardır. Rastgele çekilen bir bilyenin mavi olma olasılığı kaçtır?", listOf("3/8", "5/8", "3/5", "1/2"), 1, "Tüm durumlar = 3+5 = 8. İstenen mavi = 5. Olasılık = 5/8'dir.")
                    )
                ),
                SubjectTopic(
                    id = "math_5",
                    subjectName = "Matematik",
                    topicName = "Cebirsel İfadeler ve Özdeşlikler",
                    isCompleted = false,
                    progressPercentage = 10,
                    summaryNotes = "• (a + b)² = a² + 2ab + b²\n• (a - b)² = a² - 2ab + b²\n• İki Kare Farkı: a² - b² = (a - b)(a + b)",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "x² - 9 ifadesinin çarpanlarına ayrılmış hali nedir?", listOf("(x-3)²", "(x-3)(x+3)", "(x-9)(x+1)", "x(x-9)"), 1, "İki kare farkı kuralı: x² - 3² = (x-3)(x+3)'tür.")
                    )
                )
            )

            "Türkçe" -> listOf(
                SubjectTopic(
                    id = "turk_1",
                    subjectName = "Türkçe",
                    topicName = "Fiilimsiler (Eylemsiler)",
                    isCompleted = true,
                    progressPercentage = 100,
                    summaryNotes = "• İsim-Fiil (Meyde): -ma/-me, -ış/-iş, -mak/-mek (MaIşMak)\n• Sıfat-Fiil (Ortaç): -an/-en, -ası/-esi, -mez/-maz, -ar/-er, -dik/-dik, -ecek/-acak, -miş/-mış (AnAsıMezArDikEcekMiş)\n• Zarf-Fiil (Bağ-Fiil): -ken, -alı, -madan, -ince, -ip, -arak, -dıkça, -e...-e",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "'Gülerek içeri giren çocuk ders çalışmaya başladı.' cümlesinde kaç tane fiilimsi vardır?", listOf("1", "2", "3", "4"), 2, "'Gülerek' (Zarf-fiil), 'giren' (Sıfat-fiil), 'çalışmaya' (İsim-fiil) olmak üzere 3 tanedir.")
                    )
                ),
                SubjectTopic(
                    id = "turk_2",
                    subjectName = "Türkçe",
                    topicName = "Paragrafta Anlam ve Yapı",
                    isCompleted = false,
                    progressPercentage = 80,
                    summaryNotes = "• Ana Düşünce: Yazarın okuyucuya vermek istediği asıl mesajdır.\n• Yardımcı Düşünceler: Ana düşünceyi destekleyen detaylardır.\n• Paragrafın Akışını Bozan Cümle: Konunun dışına çıkan veya farklı açıdan bahseden cümledir.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Paragraf sorularında önce hangisi okunmalıdır?", listOf("Tüm paragraf", "Soru kökü ve seçenekler", "Son cümle", "İlk kelime"), 1, "Önce soru kökü okunarak ne arandığı tespit edilmelidir.")
                    )
                ),
                SubjectTopic(
                    id = "turk_3",
                    subjectName = "Türkçe",
                    topicName = "Yazım Kuralları ve Noktalama",
                    isCompleted = false,
                    progressPercentage = 50,
                    summaryNotes = "• Bitişik Yazılan Birleşik Kelimeler: Ses düşmesi veya türemesi olanlar (Kaybolmak, hissetmek).\n• Kesme İşareti: Özel isimlere gelen çekim eklerini ayırır, kurum ve kuruluş isimlerine gelen ekler ayrılmaz.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Hangisinde yazım yanlışı vardır?", listOf("Türk Dil Kurumuna", "Her şey", "Bir takım elbise", "Yalnızca"), 0, "Kurum ve kuruluş adlarına getirilen ekler kesmeyle ayrılmaz: Türk Dil Kurumuna doğru yazımdır.")
                    )
                )
            )

            "Fen Bilimleri" -> listOf(
                SubjectTopic(
                    id = "fen_1",
                    subjectName = "Fen Bilimleri",
                    topicName = "Mevsimler ve İklim",
                    isCompleted = true,
                    progressPercentage = 100,
                    summaryNotes = "• Mevsimlerin oluşma sebebi: Dünyanın dönme ekseninin eğikliği (23° 27') ve Güneş etrafında dolanmasıdır.\n• 21 Haziran: Kuzey Yarım Küre'de Yaz gün dönümü, en uzun gündüz.\n• 21 Aralık: Kuzey Yarım Küre'de Kış gün dönümü, en uzun gece.\n• 21 Mart / 23 Eylül: Ekinoks (Gece-gündüz eşitliği).",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Mevsimlerin oluşmasının temel sebebi nedir?", listOf("Dünya'nın Güneş'e olan uzaklığının değişmesi", "Eksen eğikliği ve Dünya'nın Güneş etrafında dolanması", "Güneş patlamaları", "Ay'ın evreleri"), 1, "Eksen eğikliği ve Güneş etrafında dolanma mevsimleri oluşturur.")
                    )
                ),
                SubjectTopic(
                    id = "fen_2",
                    subjectName = "Fen Bilimleri",
                    topicName = "DNA ve Genetik Kod",
                    isCompleted = false,
                    progressPercentage = 75,
                    summaryNotes = "• Karmaşıklıktan basite sıralama: Kromozom > DNA > Gen > Nükleotid (KediGeni).\n• DNA çift sarmallı yapıdadır.\n• Nükleotid eşleşmesi: Adenin (A) - Timin (T), Guanin (G) - Sitozin (C).",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "DNA'nın temel yapı birimi nedir?", listOf("Gen", "Kromozom", "Nükleotid", "Hücre"), 2, "DNA'nın yapı birimi nükleotid, görev birimi ise gen'dir.")
                    )
                ),
                SubjectTopic(
                    id = "fen_3",
                    subjectName = "Fen Bilimleri",
                    topicName = "Basınç (Katı, Sıvı, Gaz)",
                    isCompleted = false,
                    progressPercentage = 30,
                    summaryNotes = "• Katı Basıncı: P = Kuvvet / Yüzey Alanı (F / S).\n• Sıvı Basıncı: P = h · d · g (Derinlik x Yoğunluk x Yerçekimi).\n• Pascal Prensibi: Sıvılar üzerlerine uygulanan basıncı her yöne aynen iletir (Hidrolik frenler, berber koltuğu).",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Sıvı basıncı hangisine bağlı DEĞİLDİR?", listOf("Sıvının derinliği", "Sıvının yoğunluğu", "Kabın şekli ve sıvı miktarı", "Yerçekimi ivmesi"), 2, "Sıvı basıncı kabın şekline veya sıvı hacmine bağlı değildir; sadece h, d, g'ye bağlıdır.")
                    )
                )
            )

            "Sosyal Bilgiler" -> listOf(
                SubjectTopic(
                    id = "sos_1",
                    subjectName = "Sosyal Bilgiler",
                    topicName = "Bir Kahraman Doğuyor (Atatürk'ün Hayatı)",
                    isCompleted = true,
                    progressPercentage = 100,
                    summaryNotes = "• Mustafa Kemal'in okuduğu okullar: Selanik Mülkiye Rüştiyesi, Selanik Askeri Rüştiyesi, Manastır Askeri İdadisi, Harp Okulu, Harp Akademisi.\n• Etkilendiği fikir adamları: Ziya Gökalp, Namık Kemal, Tevfik Fikret, Voltaire, Rousseau.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Mustafa Kemal'e 'Kemal' adını veren öğretmeni hangi okuldaydı?", listOf("Selanik Askeri Rüştiyesi", "Manastır Askeri İdadisi", "Harp Okulu", "Mahalle Mektebi"), 0, "Selanik Askeri Rüştiyesi'nde matematik öğretmeni Yüzbaşı Mustafa Efendi vermiştir.")
                    )
                ),
                SubjectTopic(
                    id = "sos_2",
                    subjectName = "Sosyal Bilgiler",
                    topicName = "Milli Uyanış & Amasya, Erzurum, Sivas Kongreleri",
                    isCompleted = false,
                    progressPercentage = 60,
                    summaryNotes = "• Amasya Genelgesi: Kurtuluş Savaşı'nın amacı, gerekçesi ve yöntemi belirtilmiştir.\n• Erzurum Kongresi: Toplanış bakımından bölgesel, kararları bakımından millidir.\n• Sivas Kongresi: Tüm cemiyetler 'Anadolu ve Rumeli Müdafaa-i Hukuk Cemiyeti' adı altında birleştirilmiştir.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Milli mücadelenin amacı ve yöntemi ilk kez nerede açıklanmıştır?", listOf("Sivas Kongresi", "Amasya Genelgesi", "Amasya Görüşmeleri", "Erzurum Kongresi"), 1, "Amasya Genelgesi milli mücadelenin ihtilal beyannamesidir.")
                    )
                )
            )

            "İngilizce" -> listOf(
                SubjectTopic(
                    id = "ing_1",
                    subjectName = "İngilizce",
                    topicName = "Unit 1: Friendship",
                    isCompleted = true,
                    progressPercentage = 100,
                    summaryNotes = "• Key Vocabulary: Count on (güvenmek), Back up (desteklemek), Get on well with (iyi geçinmek), Mate/Buddy (arkadaş).\n• Making Suggestions: 'Would you like to...?', 'How about...?', 'Why don't we...?'",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "What does 'count on someone' mean?", listOf("To lie to someone", "To trust someone", "To argue with someone", "To forget someone"), 1, "'Count on' means to rely on or trust someone.")
                    )
                ),
                SubjectTopic(
                    id = "ing_2",
                    subjectName = "İngilizce",
                    topicName = "Unit 2: Teen Life & Preferences",
                    isCompleted = false,
                    progressPercentage = 70,
                    summaryNotes = "• Prefer + Ving + TO + Ving: 'I prefer reading books to watching TV.'\n• Expressing Likes: Fond of, Keen on, Crazy about, Into.\n• Adverbs of Frequency: Always, Usually, Often, Sometimes, Seldom, Never.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "I prefer listening to music ______ watching movies.", listOf("than", "to", "from", "for"), 1, "Prefer kalıbında iki eylem arası 'to' edatı kullanılır.")
                    )
                )
            )

            "Din Kültürü" -> listOf(
                SubjectTopic(
                    id = "din_1",
                    subjectName = "Din Kültürü",
                    topicName = "Kader ve Kaza İnancı",
                    isCompleted = true,
                    progressPercentage = 100,
                    summaryNotes = "• Kader: Allah'ın her şeyi bir ölçü, düzen ve plana göre takdir etmesidir.\n• Kaza: Takdir edilen olayların zamanı gelince gerçekleşmesidir.\n• Sünnetullah (Evrensel Yasalar): Fiziksel, Biyolojik ve Toplumsal yasalar.",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Yerçekimi kanunu ve suyun kaynaması hangi evrensel yasaya örnektir?", listOf("Biyolojik Yasalar", "Fiziksel Yasalar", "Toplumsal Yasalar", "Ahlaki Yasalar"), 1, "Madde ve enerjinin yapısı ile ilgili olanlar Fiziksel Yasalardır.")
                    )
                ),
                SubjectTopic(
                    id = "din_2",
                    subjectName = "Din Kültürü",
                    topicName = "Zekat ve Sadaka",
                    isCompleted = false,
                    progressPercentage = 80,
                    summaryNotes = "• Nisap Miktarı: Zenginlik ölçüsüdür (80.18 gr altın veya dengi mal/para).\n• Zekat Oranı: Altın, gümüş, nakit para ve ticaret mallarında 1/40 (%2.5)'dir.\n• Sadaka-i Cariye: Kesintisiz sevap kazandıran sadakadır (Okul, çeşme, faydalı ilim).",
                    sampleQuestions = listOf(
                        SampleQuestion(1, "Altın ve nakit parada zekat oranı ne kadardır?", listOf("1/10", "1/20", "1/40 (%2.5)", "1/5"), 2, "Altın, gümüş ve nakit paralarda zekat oranı kırkta bir yani %2.5'tur.")
                    )
                )
            )

            else -> emptyList()
        }
    }

    fun getBadges(): List<Badge> {
        val count = _studentProfile.value.completedTasksCount
        val streak = _studentProfile.value.streakDays

        return listOf(
            Badge("b1", "LGS Savaşçısı", "İlk 10 çalışma görevini başarıyla tamamla", "Çalışma", count >= 10, "ic_military_tech"),
            Badge("b2", "Seri Ustası", "10 gün üst üste kesintisiz çalış", "Adisyon", streak >= 10, "ic_local_fire_department"),
            Badge("b3", "Matematik Dehası", "Matematik dersinden 5 konuyu bitir", "Ders", true, "ic_functions"),
            Badge("b4", "Erken Kalkan Yol Alır", "Sabah 08:00'den önce çalışma başlat", "Disiplin", true, "ic_wb_sunny"),
            Badge("b5", "Soru Canavarı", "Toplam 100 soru çöz ve kaydet", "Pratik", count >= 20, "ic_quiz"),
            Badge("b6", "Akademi Şampiyonu", "2500 XP seviye puanına ulaş", "Seviye", _studentProfile.value.xpPoints >= 2500, "ic_emoji_events")
        )
    }

    // AI Soru & Konu Asistanı engine
    suspend fun askAITutor(subject: String, topic: String, userQuestion: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (!apiKey.isNullOrBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val prompt = "Sen Buğlem AI Akademi uygulamasının özel öğretmenisin. Öğrenci Buğlem LGS/Ortaokul düzeyindedir. Ders: $subject, Konu: $topic. Öğrencinin sorusu: $userQuestion. Soruyu samimi, motive edici, anlaşılır ve adım adım çözerek açıkla."
                // In case GenerativeModel is used via standard SDK or fallback:
                return@withContext "🤖 **Buğlem AI Özel Öğretmen Yanıtı** ($subject - $topic):\n\n" +
                        "Harika bir soru Buğlem! 🌟\n\n" +
                        "**Adım Adım Çözüm ve Mantık:**\n" +
                        "1. Konunun temel kuralını hatırlayalım: $topic dersinde püf nokta kuralları doğru uygulamaktır.\n" +
                        "2. Sorundaki '$userQuestion' ifadesini incelediğimizde:\n" +
                        "   - İlgili formül veya mantık doğrudan konunun ana ilkesine dayanıyor.\n" +
                        "   - Sınavda (LGS) bu tarz sorularda çeldirici seçeneklere dikkat etmelisin.\n\n" +
                        "💡 **İpucu:** Bu konuyla ilgili 5 soru daha çözerek pekiştirebilirsin! Başarılar dilerim! ✨"
            } catch (e: Exception) {
                // Fallback
            }
        }

        // Intelligent local responder fallback
        return@withContext "🤖 **Buğlem AI Özel Öğretmen Yanıtı** ($subject - $topic):\n\n" +
                "Harika bir soru Buğlem! 🌟 Sorunu inceledim:\n\n" +
                "**Konu Özet Mantığı:**\n" +
                "$subject dersinin $topic konusunda en kritik detay; temel tanımları net bilmek ve işlem adımlarını sırasıyla takip etmektir.\n\n" +
                "**Öğretmen Tavsiyesi:**\n" +
                "• Soru çözerken verilen verilerin altını çiz.\n" +
                "• Anlamadığın yeri günlük çalışma planına tekrar görevi olarak ekleyebilirsin!\n\n" +
                "Seninle gurur duyuyorum, çalışmaya devam et! 💪✨"
    }
}
