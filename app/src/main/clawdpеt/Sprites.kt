package com.example.clawdpet

class Sprite(
    val body: Array<String>,
    val legsA: Array<String>,
    val legsB: Array<String>,
    private val palette: Map<Char, Int>,
    val eyeChar: Char,
    val eyeBaseChar: Char,
    val eyeTopRow: Int,
    val thinEyes: Boolean,
    val cheeks: List<Pair<Int, Int>>,
    val cheekColor: Int,
    val eatClosed: List<Pair<Int, Int>>,
    val eatOpen: List<Pair<Int, Int>>,
    val mouthColor: Int,
    val hangCells: List<Triple<Int, Int, Char>>,
    val foodStyle: Int,
    val canPoop: Boolean,
    val scale: Float,
    val phrases: Map<String, List<String>>,
    val shutCells: List<Triple<Int, Int, Char>> = emptyList()
) {
    fun color(ch: Char): Int = palette[ch] ?: 0xFFFF00FF.toInt()
}

object Sprites {
    val CLAWD_COLORS = intArrayOf(0xFFD97757.toInt(), 0xFF4FBF98.toInt(), 0xFF9B8AEE.toInt())

    fun create(character: Int, colorIndex: Int): Sprite =
        when (character) {
            1 -> shun(colorIndex)
            2 -> raccoon(colorIndex)
            else -> clawd(colorIndex)
        }

    private fun raccoon(ci: Int): Sprite {
        val warm = ci >= 1
        val g = if (warm) 0xFFC48A5A.toInt() else 0xFF8E8E9A.toInt()
        val d = if (warm) 0xFF6B4228.toInt() else 0xFF3A3A47.toInt()
        val w = if (warm) 0xFFF8EBD8.toInt() else 0xFFF2F2F5.toInt()
        val o = if (warm) 0xFF3A2418.toInt() else 0xFF25252E.toInt()
        val n = if (warm) 0xFF1A1210.toInt() else 0xFF17171D.toInt()
        val l = if (warm) 0xFFE8C9A8.toInt() else 0xFFC9C9D6.toInt()
        return Sprite(
            body = arrayOf(
                "............OO........OO........",
                "...........OGGO......OGGO.......",
                "...........OGDGO....OGDGO.......",
                "..........OGGDDGOOOOGDDGGO......",
                ".........OGGGGGGGGGGGGGGGGO.....",
                "........OGGGGGGGGGGGGGGGGGGO....",
                ".....OO.OGGGGGGGGGGGGGGGGGGO....",
                "....ODDOOGGGDDDGWWWWGDDDGGGO....",
                "...ODDDGOGGDDkkDWWWWDkkDDGGO....",
                "...OGGGGOGGDDkkDWWWWDkkDDGGO....",
                "...OGGGGOGGGDDDWWWWWWDDDGGGO....",
                "...ODDDDOGGWWWWWWNNWWWWWWGGO....",
                "...ODDDDOGGWWWWWWWWWWWWWWGGO....",
                "...OGGGGOOGWWWWWWWWWWWWWWGO.....",
                "...OGGGGGOOGGGWWWWWWWWGGGO......",
                "...ODDDDDDDGGGWWWWWWWWGGGO......",
                "....ODDDDDDGGGWWWWWWWWGGGO......",
                "....OGGGGGGGGGWWWWWWWWGGGGO.....",
                ".....OGGGGGGGGGWWWWWWGGGGGO....."
            ),
            legsA = arrayOf(
                "......OOOODDDOOOOOODDDOOOO......",
                ".........ODDDO....ODDDO.........",
                "..........OOO......OOO.........."
            ),
            legsB = arrayOf(
                "......OOOOODDDOOOOODDDOOOO......",
                "..........ODDO...ODDDDO.........",
                "...........OO.....OOOO.........."
            ),
            palette = mapOf('O' to o, 'G' to g, 'D' to d, 'W' to w, 'N' to n, 'k' to n, 'w' to l),
            eyeChar = 'k',
            eyeBaseChar = 'D',
            eyeTopRow = 8,
            thinEyes = false,
            cheeks = listOf(12 to 12, 13 to 12, 19 to 12, 18 to 12),
            cheekColor = 0xFFFF9FB0.toInt(),
            eatClosed = listOf(17 to 12, 18 to 12),
            eatOpen = listOf(17 to 12, 18 to 12, 17 to 13, 18 to 13),
            mouthColor = n,
            hangCells = listOf(Triple(12, 1, 'D'), Triple(13, 1, 'D'), Triple(22, 1, 'D'), Triple(23, 1, 'D'), Triple(12, 2, 'D'), Triple(13, 2, 'D'), Triple(22, 2, 'D'), Triple(23, 2, 'D')),
            foodStyle = 0,
            canPoop = false,
            scale = 0.4f,
            shutCells = listOf(Triple(13, 8, 'D'), Triple(13, 9, 'w'), Triple(14, 8, 'D'), Triple(14, 9, 'w'), Triple(21, 8, 'D'), Triple(21, 9, 'w'), Triple(22, 8, 'D'), Triple(22, 9, 'w')),
            phrases = mapOf(
                "hello" to listOf(
                    "Привет! Я Енот", "Ого, ты тут! Я ничего не брал", "Привет! Что у тебя блестящее?"
                ),
                "idle" to listOf(
                    "Я не ворую, я беру на хранение", "Полоскать или не полоскать?",
                    "Где тут мусорка? Я просто интересуюсь", "Мои лапки созданы для чужих вещей",
                    "Лапки чешутся что-нибудь утащить", "Кто оставил телефон без присмотра? Я присмотрю",
                    "Ты принёс что-нибудь блестящее?", "Сейчас бы ополоснуть что-нибудь",
                    "Я ночной житель, так что это мой час", "У меня маска, но я хороший",
                    "Полоски — это не диета, это стиль", "Не забудь попить воды",
                    "Осанка! Выпрями спину", "Ты молодец!", "Тут уютно, мне нравится"
                ),
                "tap" to listOf("Ой!", "Эй!", "Кто тут?", "Чего тебе?", "Фыр!", "Щекотно!"),
                "annoyed" to listOf(
                    "Хватит тыкать, а то стащу твой телефон!", "Всё, я обиделся", "Фыр-фыр! Полегче!"
                ),
                "pet" to listOf(
                    "Мрр…", "Ещё почеши за ухом", "Приятно ♥", "Хи-хи", "Я сейчас растаю"
                ),
                "feed" to listOf("Еда! Дайте, дайте!", "Что-то вкусное падает!", "Это мне? Беру!"),
                "eat" to listOf(
                    "Ням!", "Хрум-хрум", "Только сначала ополосну… ладно, и так сойдёт",
                    "Вкусно!", "Мммм!", "Добавки!"
                ),
                "full" to listOf("Больше не влезет… ладно, ещё кусочек", "Пузико полное", "Я теперь круглый"),
                "spit" to listOf("Ладно, отдаю!", "Тьфу!", "Ой, не бей!", "Забирай…"),
                "wake" to listOf("А? Я не спал!", "*зевает*", "Пять минуточек…", "Я просто закрыл глаза"),
                "sleepy" to listOf("Глазки слипаются…", "Посплю чуть-чуть…", "Зззз…"),
                "drag" to listOf("Ааа!", "Куда меня несёшь?", "Поставь на место!", "Это похищение!"),
                "throw" to listOf("Уиии!", "Я лечу!", "Ваааа!", "Енот-ракета!"),
                "dizzy" to listOf("Голова кружится…", "@_@", "Где я?", "Звёздочки…"),
                "land_hard" to listOf("Ай!", "Больно!", "Это было смело", "Хвост отлежал"),
                "hang" to listOf("Висеть — моё призвание", "Держусь лапками!", "Я не упаду… наверное"),
                "battery_low" to listOf(
                    "Заряд на нуле… я тоже проголодался", "Кормите телефон! Срочно!"
                )
            )
        )
    }

    private fun clawd(ci: Int): Sprite {
        val bodyColor = CLAWD_COLORS[ci.coerceIn(0, CLAWD_COLORS.size - 1)]
        return Sprite(
            body = arrayOf(
                "..XXXXXXXXXX..",
                "..XXXXXXXXXX..",
                "..XXkXXXXkXX..",
                "..XXkXXXXkXX..",
                "XXXXXXXXXXXXXX",
                "XXXXXXXXXXXXXX",
                "..XXXXXXXXXX..",
                "..XXXXXXXXXX.."
            ),
            legsA = arrayOf("..X.X....X.X..", "..X.X....X.X.."),
            legsB = arrayOf("...X.X..X.X...", "...X.X..X.X..."),
            palette = mapOf('X' to bodyColor, 'k' to 0xFF1A1A1A.toInt()),
            eyeChar = 'k',
            eyeBaseChar = 'X',
            eyeTopRow = 2,
            thinEyes = false,
            cheeks = listOf(2 to 3, 11 to 3),
            cheekColor = 0xFFFF8FA3.toInt(),
            eatClosed = (5..8).map { it to 4 },
            eatOpen = (5..8).map { it to 5 },
            mouthColor = 0xFF1A1A1A.toInt(),
            hangCells = (0..3).flatMap { r -> listOf(0, 1, 12, 13).map { c -> Triple(c, r, 'X') } },
            foodStyle = 0,
            canPoop = true,
            scale = 1f,
            phrases = emptyMap()
        )
    }

    private class ShunArt(
        val body: Array<String>,
        val legsA: Array<String>,
        val legsB: Array<String>,
        val palette: Map<Char, Int>,
        val cheeks: List<Pair<Int, Int>>,
        val mouth: List<Pair<Int, Int>>,
        val mouthOpen: List<Pair<Int, Int>>,
        val hang: List<Triple<Int, Int, Char>>,
        val shut: List<Triple<Int, Int, Char>>
    )

    private val SHUN_BROWN = ShunArt(
        body = arrayOf(
            "..........aa.....aaa...........",
            ".........abba...abbba..........",
            "...cc...abbdea.aeedbba....cc...",
            "...ccc.affeggeaaeggeffa..ccc...",
            "...hccaffebbbbbbbbbbeffaccch...",
            "....haffebbbeebbeebbbeffahh....",
            ".....afebbbibebbeiibbefffa.....",
            "....affjbbklbmnnmolkbbjffa.....",
            "....afjbbklopnnnnnolkbbjfba....",
            "...abbjppkogpffggbonkppjbba....",
            "...abjqpklbggpfggbgokppqbba....",
            "..abbqrqkfbgfffggbfffkqrqbba...",
            "..abbjspkbeffffffebbbkpsjbba...",
            "..abetukbbebbbbbbebbbkputbba...",
            "..aeejkkbevebbbbevebbkkkjbeea..",
            ".aeeejkjwxxveeeexxxwbkjkybeea..",
            ".aeeeykjzaaaAAAaaaazbkjkyeeea..",
            ".aeeBykCxDEDAAAADEDxCjykyeeea..",
            ".aBeBykCFcGcAAAAcGcFCjHkyeeBBa.",
            ".aBBBykIJKKKAAAAKKKJCjkyjaBBBa.",
            "aBBeaykILLAAAMNAALLLCjkyjaaeBBa",
            "aaaa.yjyIIIIIIIIIIIIyjyeja.aaaa",
            "......yjyeeaAOPPOLLayjyQca.....",
            "......yjycajRPOSjvAyjyQpHa....."
        ),
        legsA = arrayOf(
            ".....aBaaaTjSvRjTUAaaapjHBa....",
            "....aBavAAaVLWLVUSavAAaHBeBa...",
            ".....aavAAaaaaaaaaavAAaaaaa....",
            ".......aaa.........aaa........."
        ),
        legsB = arrayOf(
            ".....aBaaaTjSvRjTUAaaapjHBa....",
            "....aBavAAaVLWLVUSavAAaHBeBa...",
            ".....aaaaaaaaaaaaaavAAaaaaa....",
            "...................aaa........."
        ),
        palette = mapOf(
            'A' to 0xFFFFE9DB.toInt(),
            'B' to 0xFF593A33.toInt(),
            'C' to 0xFF453E4D.toInt(),
            'D' to 0xFF5E263A.toInt(),
            'E' to 0xFFFFFFFF.toInt(),
            'F' to 0xFFD8D8E6.toInt(),
            'G' to 0xFF623D41.toInt(),
            'H' to 0xFF3A3541.toInt(),
            'I' to 0xFF6A344E.toInt(),
            'J' to 0xFFF5F5FF.toInt(),
            'K' to 0xFFFF9391.toInt(),
            'L' to 0xFFFFD1CA.toInt(),
            'M' to 0xFFF29F8D.toInt(),
            'N' to 0xFFF6C1B6.toInt(),
            'O' to 0xFFA28242.toInt(),
            'P' to 0xFFF1B62C.toInt(),
            'Q' to 0xFFA61E19.toInt(),
            'R' to 0xFF7D8394.toInt(),
            'S' to 0xFF9FADBE.toInt(),
            'T' to 0xFFE5F2F8.toInt(),
            'U' to 0xFFBCCAD6.toInt(),
            'V' to 0xFFCDDAE4.toInt(),
            'W' to 0xFFE6937E.toInt(),
            'a' to 0xFF000000.toInt(),
            'b' to 0xFF84715A.toInt(),
            'c' to 0xFFE33939.toInt(),
            'd' to 0xFF96826A.toInt(),
            'e' to 0xFF70574B.toInt(),
            'f' to 0xFF9C886F.toInt(),
            'g' to 0xFFB09C81.toInt(),
            'h' to 0xFF8F110D.toInt(),
            'i' to 0xFF462E2D.toInt(),
            'j' to 0xFF4F4B5A.toInt(),
            'k' to 0xFF5F585C.toInt(),
            'l' to 0xFF9E9C9C.toInt(),
            'm' to 0xFFB0B5B8.toInt(),
            'n' to 0xFFDDE8EA.toInt(),
            'o' to 0xFFC0C2C0.toInt(),
            'p' to 0xFF6F6661.toInt(),
            'q' to 0xFFA53F3F.toInt(),
            'r' to 0xFFC16967.toInt(),
            's' to 0xFF9FA19F.toInt(),
            't' to 0xFFB3BABC.toInt(),
            'u' to 0xFF888787.toInt(),
            'v' to 0xFFFFB19D.toInt(),
            'w' to 0xFF8F4D4E.toInt(),
            'x' to 0xFF4D2729.toInt(),
            'y' to 0xFF393445.toInt(),
            'z' to 0xFF663132.toInt()
        ),
        cheeks = listOf(9 to 20, 10 to 20, 17 to 20, 18 to 20),
        mouth = listOf(13 to 20, 14 to 20),
        mouthOpen = listOf(13 to 20, 14 to 20, 13 to 21, 14 to 21),
        hang = listOf(Triple(10, 0, 'A'), Triple(10, 1, 'A'), Triple(11, 0, 'A'), Triple(11, 1, 'A'), Triple(17, 0, 'A'), Triple(17, 1, 'A'), Triple(18, 0, 'A'), Triple(18, 1, 'A'), Triple(19, 0, 'A'), Triple(19, 1, 'A')),
        shut = listOf(Triple(8, 16, 'A'), Triple(9, 16, 'A'), Triple(10, 16, 'A'), Triple(11, 16, 'A'), Triple(16, 16, 'A'), Triple(17, 16, 'A'), Triple(18, 16, 'A'), Triple(19, 16, 'A'), Triple(8, 17, 'A'), Triple(9, 17, 'A'), Triple(10, 17, 'A'), Triple(11, 17, 'A'), Triple(16, 17, 'A'), Triple(17, 17, 'A'), Triple(18, 17, 'A'), Triple(19, 17, 'A'), Triple(8, 18, 'w'), Triple(19, 18, 'w'), Triple(9, 18, 'x'), Triple(18, 18, 'x'), Triple(10, 18, 'x'), Triple(17, 18, 'x'), Triple(11, 18, 'A'), Triple(16, 18, 'A'), Triple(8, 19, 'z'), Triple(19, 19, 'z'), Triple(9, 19, 'a'), Triple(18, 19, 'a'), Triple(10, 19, 'a'), Triple(17, 19, 'a'), Triple(11, 19, 'x'), Triple(16, 19, 'x'), Triple(15, 16, 'A'))
    )

    private val SHUN_SILVER = ShunArt(
        body = arrayOf(
            "..........aa.......aa..........",
            ".........abba.....abba.........",
            "...cc...abbdea.a.aedbba...cc...",
            "...ccc.affeggeaaaeggeffa.ccc...",
            "...hccaffebbbbbbbbbbbeffacch...",
            "....haffebbbggbbbggbbbeffah....",
            ".....afebbbddgbbbgddbbbefa.....",
            "....affibbgejkjjjkjegbbiffa....",
            "....afibbgejkjjjjjkjegbbifa....",
            "...abbieegblkkkkkkklbgeeibba...",
            "...abieegfbjjffjffjjbfgeeiba...",
            "..abbieegfbjfffjfffjbfgeeibba..",
            "..abbigegbgfffffffffgbgegibba..",
            "..abeiggbbgbbbbbbbbbgbbggieba..",
            "..aeeimgbgngbbbbgngbocggibeea..",
            ".aeeeimignnnggggnnngocigpbeea..",
            ".aeeepqiaaaarrraaaagccigpeeea..",
            ".aeegpqsrttrrrrrttrrccpgpeeea..",
            ".agegpcsrccrrrrrccrrciugpeegga.",
            ".agggpcvrwwrrrrrwwrrcigppaggga.",
            "aggeapcvxxryyyyyrxxxsigppaaegga",
            "aaaa.pcpvvvvvvvvvvvvpipepa.aaaa",
            "......pzpeeanABBAxxapipCca.....",
            "......pDpcaAEAFAEnrpipCgba....."
        ),
        legsA = arrayOf(
            ".....agaaaFEAnAEFBraaagpbga....",
            "....aganrraGxHxGBAanrrabgega...",
            ".....aanrraaaaaaaaanrraaaaa....",
            ".......aaa.........aaa........."
        ),
        legsB = arrayOf(
            ".....agaaaFEAnAEFBraaagpbga....",
            "....aganrraGxHxGBAanrrabgega...",
            ".....aaaaaaaaaaaaaanrraaaaa....",
            "...................aaa........."
        ),
        palette = mapOf(
            'A' to 0xFF9FADBE.toInt(),
            'B' to 0xFFBCCAD6.toInt(),
            'C' to 0xFFA61E19.toInt(),
            'D' to 0xFFBC4D53.toInt(),
            'E' to 0xFF7D8394.toInt(),
            'F' to 0xFFE5F2F8.toInt(),
            'G' to 0xFFCDDAE4.toInt(),
            'H' to 0xFFE6937E.toInt(),
            'a' to 0xFF000000.toInt(),
            'b' to 0xFFDEE4E9.toInt(),
            'c' to 0xFFE33939.toInt(),
            'd' to 0xFF6F7183.toInt(),
            'e' to 0xFFB4BAC4.toInt(),
            'f' to 0xFFEDF4FA.toInt(),
            'g' to 0xFF8B91A0.toInt(),
            'h' to 0xFF8F110D.toInt(),
            'i' to 0xFF707284.toInt(),
            'j' to 0xFFFAFAFA.toInt(),
            'k' to 0xFFD3D9DF.toInt(),
            'l' to 0xFFC9CFD6.toInt(),
            'm' to 0xFFAF6D75.toInt(),
            'n' to 0xFFFFB19D.toInt(),
            'o' to 0xFFE27B7D.toInt(),
            'p' to 0xFF5D5D71.toInt(),
            'q' to 0xFFC5575C.toInt(),
            'r' to 0xFFFFE9DB.toInt(),
            's' to 0xFF4C4A5A.toInt(),
            't' to 0xFF5E263A.toInt(),
            'u' to 0xFF3A3541.toInt(),
            'v' to 0xFF6A344E.toInt(),
            'w' to 0xFFFF9391.toInt(),
            'x' to 0xFFFFD1CA.toInt(),
            'y' to 0xFFFCEADE.toInt(),
            'z' to 0xFFD54042.toInt()
        ),
        cheeks = listOf(9 to 20, 10 to 20, 17 to 20, 18 to 20),
        mouth = listOf(13 to 20, 14 to 20),
        mouthOpen = listOf(13 to 20, 14 to 20, 13 to 21, 14 to 21),
        hang = listOf(Triple(10, 0, 'r'), Triple(10, 1, 'r'), Triple(11, 0, 'r'), Triple(11, 1, 'r'), Triple(17, 0, 'r'), Triple(17, 1, 'r'), Triple(18, 0, 'r'), Triple(18, 1, 'r'), Triple(19, 0, 'r'), Triple(19, 1, 'r')),
        shut = listOf(Triple(8, 16, 'r'), Triple(9, 16, 'r'), Triple(10, 16, 'r'), Triple(11, 16, 'r'), Triple(15, 16, 'r'), Triple(16, 16, 'r'), Triple(17, 16, 'r'), Triple(18, 16, 'r'), Triple(8, 17, 'r'), Triple(9, 17, 'r'), Triple(10, 17, 'r'), Triple(11, 17, 'r'), Triple(15, 17, 'r'), Triple(16, 17, 'r'), Triple(17, 17, 'r'), Triple(18, 17, 'r'), Triple(8, 18, 'r'), Triple(9, 18, 'r'), Triple(10, 18, 'r'), Triple(11, 18, 'r'), Triple(15, 18, 'r'), Triple(16, 18, 'r'), Triple(17, 18, 'r'), Triple(18, 18, 'r'), Triple(8, 19, 'a'), Triple(9, 19, 'a'), Triple(10, 19, 'a'), Triple(11, 19, 'a'), Triple(15, 19, 'a'), Triple(16, 19, 'a'), Triple(17, 19, 'a'), Triple(18, 19, 'a'))
    )

    private fun shun(ci: Int): Sprite {
        val a = if (ci >= 1) SHUN_SILVER else SHUN_BROWN
        return Sprite(
            body = a.body,
            legsA = a.legsA,
            legsB = a.legsB,
            palette = a.palette,
            eyeChar = '~',
            eyeBaseChar = 'A',
            eyeTopRow = 0,
            thinEyes = false,
            cheeks = a.cheeks,
            cheekColor = 0xFFFF6F91.toInt(),
            eatClosed = a.mouth,
            eatOpen = a.mouthOpen,
            mouthColor = 0xFF8A2F2F.toInt(),
            hangCells = a.hang,
            foodStyle = 1,
            canPoop = false,
            scale = 0.4f,
            shutCells = a.shut,
            phrases = mapOf(
                "hello" to listOf(
                    "Привет! Я Шунька", "О, ты принёс сало?", "Сало на месте? Тогда и я тут"
                ),
                "idle" to listOf(
                    "Я сало. Это не оскорбление, это титул", "Сало — это образ жизни",
                    "Кто тут сало? Я сало!", "Мечтаю о бутерброде с салом",
                    "Сало с чесноком — вот это любовь", "Чёрный хлеб, сало и покой",
                    "А ты пробовал сало с горчицей?", "Сало не ждёт, сало зовёт",
                    "Мои клинки точные, а сало нарезано ещё точнее",
                    "Тише… слышу запах сала", "Пока ты работаешь, я сало охраняю",
                    "Не называй меня «сало» вслух… ладно, называй",
                    "Не забудь попить воды", "Осанка! Выпрями спину", "Ты молодец!",
                    "Я бы ударила мечом, но жалко сало"
                ),
                "tap" to listOf("Ой!", "Эй, это сало, не трогать!", "Чего тыкаешь?", "Щекотно!", "Хи!"),
                "annoyed" to listOf(
                    "Хватит тыкать, а то сала не получишь!", "Всё, я обиделась. Несите сало",
                    "Ещё раз ткнёшь — нарежу… сало"
                ),
                "pet" to listOf(
                    "Мрр… сало?", "Ещё чуть-чуть…", "Приятно ♥", "Хи-хи", "Мне хорошо, как после сала"
                ),
                "feed" to listOf("САЛО?!", "Кто сказал «сало»?!", "Это мне? Правда мне?"),
                "eat" to listOf(
                    "Ням-ням, сало!", "Хрум… я счастлива", "Сало — это сила",
                    "Мммм, с чесночком бы", "Ещё кусочек!"
                ),
                "full" to listOf(
                    "Больше не влезет… ладно, ещё один", "Объелась салом, но не жалею",
                    "Ох… теперь я точно сало"
                ),
                "spit" to listOf(
                    "Возвращаю! Но неохотно", "Ладно, держи сало", "Тьфу, подавилась!",
                    "Забирай, пока не передумала"
                ),
                "wake" to listOf("А? Где сало?", "Я не спала, я медитировала", "*зевает* Сало приснилось"),
                "sleepy" to listOf("Посплю… и во сне поем сала", "Спокойной ночи, сало…", "Зззз…"),
                "drag" to listOf("Ааа! Не роняй сало!", "Куда меня?", "Поставь на место!"),
                "throw" to listOf("Уиии!", "Лечу, как нарезанное сало!", "Ваааа!"),
                "dizzy" to listOf("Всё кружится… как сало на сковородке", "@_@", "Где я?"),
                "land_hard" to listOf("Ай!", "Приземлилась… на сало", "Мягкая посадка, но не для меня"),
                "hang" to listOf("Вишу, как сало на крючке", "Ловлю сигнал!", "Тут воздушно"),
                "battery_low" to listOf(
                    "Заряд на нуле… как и запасы сала", "Кормите телефон! Срочно!"
                )
            )
        )
    }
}
