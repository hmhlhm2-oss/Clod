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
    val shutCells: List<Triple<Int, Int, Char>> = emptyList(),
    val petCells: List<Triple<Int, Int, Char>> = emptyList(),
    val sleepBody: Array<String>? = null,
    val sleepLegs: Array<String>? = null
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
                ),
                "ask_pet" to listOf("Почеши меня за ухом!", "Погладь енота, пожалуйста"),
                "ask_carry" to listOf("Отнеси меня туда, где блестит!", "Хочу в другое место, там интереснее"),
                "neglected" to listOf("Эй, я тут! Фыр!", "Ты меня забыл? Я всё стащу!"),
                "sleeptalk" to listOf("Мм… блестяшки…", "Не трогай мою мусорку…", "Зззз…")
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
        val shut: List<Triple<Int, Int, Char>>,
        val pet: List<Triple<Int, Int, Char>>,
        val sleepBody: Array<String>,
        val sleepLegs: Array<String>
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
            '#' to 0xFFFFAEAE.toInt(),
            '0' to 0xFFFFD3C9.toInt(),
            '1' to 0xFFF5C2D1.toInt(),
            '2' to 0xFFE32D2F.toInt(),
            '3' to 0xFFFFB9B3.toInt(),
            '4' to 0xFFFFBDB9.toInt(),
            '5' to 0xFFF29081.toInt(),
            '6' to 0xFFF6AFA7.toInt(),
            '7' to 0xFFA5406A.toInt(),
            '8' to 0xFFFF8E9B.toInt(),
            '9' to 0xFFFF7896.toInt(),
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
            'X' to 0xFF4D2326.toInt(),
            'Y' to 0xFF5E2235.toInt(),
            'Z' to 0xFFFFE7EA.toInt(),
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
            'z' to 0xFF663132.toInt(),
            '%' to 0xFFB3205A.toInt(),
            '&' to 0xFFFF4D7D.toInt(),
            '*' to 0xFFFF2D6A.toInt(),
            '+' to 0xFFFF9CB8.toInt()
        ),
        cheeks = listOf(9 to 20, 10 to 20, 17 to 20, 18 to 20),
        mouth = listOf(13 to 20, 14 to 20),
        mouthOpen = listOf(13 to 20, 14 to 20, 13 to 21, 14 to 21),
        hang = listOf(Triple(10, 0, 'A'), Triple(10, 1, 'A'), Triple(11, 0, 'A'), Triple(11, 1, 'A'), Triple(17, 0, 'A'), Triple(17, 1, 'A'), Triple(18, 0, 'A'), Triple(18, 1, 'A'), Triple(19, 0, 'A'), Triple(19, 1, 'A')),
        shut = listOf(Triple(8, 16, 'A'), Triple(9, 16, 'A'), Triple(10, 16, 'A'), Triple(11, 16, 'A'), Triple(15, 16, 'A'), Triple(16, 16, 'A'), Triple(17, 16, 'A'), Triple(18, 16, 'A'), Triple(19, 16, 'A'), Triple(8, 17, 'A'), Triple(9, 17, 'A'), Triple(10, 17, 'A'), Triple(11, 17, 'A'), Triple(15, 17, 'A'), Triple(16, 17, 'A'), Triple(17, 17, 'A'), Triple(18, 17, 'A'), Triple(19, 17, 'A'), Triple(8, 18, 'w'), Triple(19, 18, 'w'), Triple(9, 18, 'x'), Triple(18, 18, 'x'), Triple(10, 18, 'x'), Triple(17, 18, 'x'), Triple(11, 18, 'A'), Triple(16, 18, 'A'), Triple(8, 19, 'z'), Triple(19, 19, 'z'), Triple(9, 19, 'a'), Triple(18, 19, 'a'), Triple(10, 19, 'a'), Triple(17, 19, 'a'), Triple(11, 19, 'x'), Triple(16, 19, 'x')),
        pet = listOf(Triple(8, 15, 'e'), Triple(9, 15, 'v'), Triple(10, 15, 'v'), Triple(16, 15, 'v'), Triple(17, 15, 'v'), Triple(18, 15, 'v'), Triple(19, 15, 'e'), Triple(8, 16, 'w'), Triple(9, 16, 'x'), Triple(10, 16, 'x'), Triple(11, 16, 'A'), Triple(15, 16, 'A'), Triple(16, 16, 'x'), Triple(17, 16, 'x'), Triple(18, 16, 'x'), Triple(19, 16, 'w'), Triple(8, 17, 'z'), Triple(9, 17, 'a'), Triple(10, 17, 'a'), Triple(11, 17, 'a'), Triple(15, 17, 'a'), Triple(16, 17, 'a'), Triple(17, 17, 'a'), Triple(18, 17, 'a'), Triple(19, 17, 'z'), Triple(8, 18, 'X'), Triple(9, 18, 'Y'), Triple(10, 18, 'Z'), Triple(11, 18, 'Y'), Triple(12, 18, '0'), Triple(13, 18, '0'), Triple(14, 18, '0'), Triple(15, 18, '0'), Triple(16, 18, 'Y'), Triple(17, 18, 'Z'), Triple(18, 18, 'Y'), Triple(19, 18, 'X'), Triple(8, 19, '1'), Triple(9, 19, '2'), Triple(10, 19, '2'), Triple(11, 19, '2'), Triple(12, 19, '3'), Triple(13, 19, '3'), Triple(14, 19, '3'), Triple(15, 19, '3'), Triple(16, 19, '2'), Triple(17, 19, '2'), Triple(18, 19, '2'), Triple(19, 19, '1'), Triple(8, 20, '4'), Triple(9, 20, '4'), Triple(10, 20, '0'), Triple(11, 20, '0'), Triple(12, 20, '0'), Triple(13, 20, '5'), Triple(14, 20, '6'), Triple(15, 20, '0'), Triple(16, 20, '0'), Triple(17, 20, '4'), Triple(18, 20, '4'), Triple(19, 20, '4'), Triple(10, 21, '%'), Triple(11, 21, '%'), Triple(12, 21, '%'), Triple(13, 21, '&'), Triple(14, 21, '%'), Triple(15, 21, '%'), Triple(16, 21, '%'), Triple(9, 22, '%'), Triple(10, 22, '&'), Triple(11, 22, '&'), Triple(12, 22, '*'), Triple(13, 22, '%'), Triple(14, 22, '+'), Triple(15, 22, '+'), Triple(16, 22, '+'), Triple(17, 22, '%'), Triple(8, 23, '%'), Triple(9, 23, '&'), Triple(10, 23, '&'), Triple(11, 23, '&'), Triple(12, 23, '&'), Triple(13, 23, '+'), Triple(14, 23, '&'), Triple(15, 23, '&'), Triple(16, 23, '&'), Triple(17, 23, '*'), Triple(18, 23, '%'), Triple(6, 24, 'a'), Triple(9, 24, '&'), Triple(10, 24, '&'), Triple(11, 24, '&'), Triple(12, 24, '&'), Triple(13, 24, '&'), Triple(14, 24, '&'), Triple(15, 24, '&'), Triple(16, 24, '&'), Triple(17, 24, '*'), Triple(18, 24, 'a'), Triple(21, 24, 'e'), Triple(5, 25, 'a'), Triple(6, 25, 'v'), Triple(7, 25, 'A'), Triple(9, 25, 'a'), Triple(10, 25, '&'), Triple(11, 25, '&'), Triple(12, 25, '&'), Triple(13, 25, '&'), Triple(14, 25, '&'), Triple(15, 25, '&'), Triple(16, 25, '*'), Triple(17, 25, 'a'), Triple(18, 25, 'v'), Triple(19, 25, 'A'), Triple(21, 25, 'a'), Triple(22, 25, 'j'), Triple(6, 26, 'v'), Triple(7, 26, 'A'), Triple(9, 26, 'a'), Triple(10, 26, '&'), Triple(11, 26, '&'), Triple(12, 26, '&'), Triple(13, 26, '&'), Triple(14, 26, '&'), Triple(15, 26, '&'), Triple(16, 26, '*'), Triple(18, 26, 'v'), Triple(19, 26, 'A'), Triple(21, 26, 'a'), Triple(6, 27, 'a'), Triple(10, 27, '%'), Triple(11, 27, '%'), Triple(12, 27, '%'), Triple(13, 27, '%'), Triple(14, 27, '%'), Triple(15, 27, '%'), Triple(16, 27, '%'), Triple(18, 27, 'a')),
        sleepBody = arrayOf(
            "...............................",
            "...............................",
            "...............................",
            "...............................",
            "...............................",
            "..........aa.....aaa...........",
            ".........abba...abbba..........",
            "...cc...abbdea.aeedbba....cc...",
            "...ccc.affeggeaaeggeffa..ccc...",
            "...hccaffebbbbbbbbbbbeffacch...",
            "....haffebbbeebbeebbbbeffah....",
            ".....afebbbibebbeiibbbbefa.....",
            "....affjbbklbmnnmolkkbbjffa....",
            "....afjbbklopnnnnnollkbbjfa....",
            "...abbjppkogpffggbonokppjbba...",
            "...abjqpklbggpfggbgoblkpqjba...",
            "..abbqrqkfbgfffggbffbfkqrqbba..",
            "..abbjspkbeffffffebbebkpsjbba..",
            "..abetukbbebbbbbbebbebbkuteba..",
            "..aeejkkbevebbbbevebvebkkjeea..",
            ".aeeejkjevvveeeevvvevvejkjeeea.",
            ".aeeeykjeAAAAAAAAAAebkjkyeeea..",
            ".aeeBykCxxxzAAAzxxxxCjykyeeea..",
            ".aBeBykCaaaaAAAaaaaaCjHkyeeBBa."
        ),
        sleepLegs = arrayOf(
            ".aBBBaaaAAAAAAAAAAAACaaajaBBBa.",
            "aBBeavAAaAAAMMMAAAAAavAAaaaeBBa",
            "aaaaavAAaIIIIIIIIIIIavAAaaaaaaa",
            ".....aaa.............aaa......."
        )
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
            ".aeeepqiraaasssaaaarccigpeeea..",
            ".aeegpqtuvwvssssvwvuccpgpeeea..",
            ".agegpctxcycsssscycxcizgpeegga.",
            ".agggpcABCCCssssCCCBcigppaggga.",
            "aggeapcADDsEEEEEsDDDtigppaaegga",
            "aaaa.pcpAAAAAAAAAAAApipepa.aaaa",
            "......pFpeeanGHHGDDapipIca.....",
            "......pJpcaGKGLGKnspipIgba....."
        ),
        legsA = arrayOf(
            ".....agaaaLKGnGKLHsaaagpbga....",
            "....aganssaMDNDMHGanssabgega...",
            ".....aanssaaaaaaaaanssaaaaa....",
            ".......aaa.........aaa........."
        ),
        legsB = arrayOf(
            ".....agaaaLKGnGKLHsaaagpbga....",
            "....aganssaMDNDMHGanssabgega...",
            ".....aaaaaaaaaaaaaanssaaaaa....",
            "...................aaa........."
        ),
        palette = mapOf(
            '0' to 0xFFA5406A.toInt(),
            '1' to 0xFFFF8E9B.toInt(),
            '2' to 0xFFFF7896.toInt(),
            '3' to 0xFFFFAEAE.toInt(),
            '4' to 0xFF4F4B5A.toInt(),
            'A' to 0xFF6A344E.toInt(),
            'B' to 0xFFF5F5FF.toInt(),
            'C' to 0xFFFF9391.toInt(),
            'D' to 0xFFFFD1CA.toInt(),
            'E' to 0xFFFCEADE.toInt(),
            'F' to 0xFFD54042.toInt(),
            'G' to 0xFF9FADBE.toInt(),
            'H' to 0xFFBCCAD6.toInt(),
            'I' to 0xFFA61E19.toInt(),
            'J' to 0xFFBC4D53.toInt(),
            'K' to 0xFF7D8394.toInt(),
            'L' to 0xFFE5F2F8.toInt(),
            'M' to 0xFFCDDAE4.toInt(),
            'N' to 0xFFE6937E.toInt(),
            'O' to 0xFF8F4D4E.toInt(),
            'P' to 0xFF70574B.toInt(),
            'Q' to 0xFF4D2326.toInt(),
            'R' to 0xFF5E2235.toInt(),
            'S' to 0xFFFFE7EA.toInt(),
            'T' to 0xFFFFD3C9.toInt(),
            'U' to 0xFFF5C2D1.toInt(),
            'V' to 0xFFE32D2F.toInt(),
            'W' to 0xFFFFB9B3.toInt(),
            'X' to 0xFFFFBDB9.toInt(),
            'Y' to 0xFFF29081.toInt(),
            'Z' to 0xFFF6AFA7.toInt(),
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
            'r' to 0xFF663132.toInt(),
            's' to 0xFFFFE9DB.toInt(),
            't' to 0xFF4C4A5A.toInt(),
            'u' to 0xFF4D2729.toInt(),
            'v' to 0xFF5E263A.toInt(),
            'w' to 0xFFFFFFFF.toInt(),
            'x' to 0xFFD8D8E6.toInt(),
            'y' to 0xFF623D41.toInt(),
            'z' to 0xFF3A3541.toInt(),
            '5' to 0xFFB3205A.toInt(),
            '6' to 0xFFFF4D7D.toInt(),
            '7' to 0xFFFF2D6A.toInt(),
            '8' to 0xFFFF9CB8.toInt()
        ),
        cheeks = listOf(9 to 20, 10 to 20, 17 to 20, 18 to 20),
        mouth = listOf(13 to 20, 14 to 20),
        mouthOpen = listOf(13 to 20, 14 to 20, 13 to 21, 14 to 21),
        hang = listOf(Triple(10, 0, 's'), Triple(10, 1, 's'), Triple(11, 0, 's'), Triple(11, 1, 's'), Triple(17, 0, 's'), Triple(17, 1, 's'), Triple(18, 0, 's'), Triple(18, 1, 's'), Triple(19, 0, 's'), Triple(19, 1, 's')),
        shut = listOf(Triple(8, 16, 's'), Triple(9, 16, 's'), Triple(10, 16, 's'), Triple(11, 16, 's'), Triple(15, 16, 's'), Triple(16, 16, 's'), Triple(17, 16, 's'), Triple(18, 16, 's'), Triple(19, 16, 's'), Triple(8, 17, 's'), Triple(9, 17, 's'), Triple(10, 17, 's'), Triple(11, 17, 's'), Triple(15, 17, 's'), Triple(16, 17, 's'), Triple(17, 17, 's'), Triple(18, 17, 's'), Triple(19, 17, 's'), Triple(8, 18, 'O'), Triple(19, 18, 'O'), Triple(9, 18, 'u'), Triple(18, 18, 'u'), Triple(10, 18, 'u'), Triple(17, 18, 'u'), Triple(11, 18, 's'), Triple(16, 18, 's'), Triple(8, 19, 'r'), Triple(19, 19, 'r'), Triple(9, 19, 'a'), Triple(18, 19, 'a'), Triple(10, 19, 'a'), Triple(17, 19, 'a'), Triple(11, 19, 'u'), Triple(16, 19, 'u')),
        pet = listOf(Triple(8, 15, 'P'), Triple(9, 15, 'n'), Triple(10, 15, 'n'), Triple(16, 15, 'n'), Triple(17, 15, 'n'), Triple(18, 15, 'n'), Triple(19, 15, 'P'), Triple(8, 16, 'O'), Triple(9, 16, 'u'), Triple(10, 16, 'u'), Triple(11, 16, 's'), Triple(15, 16, 's'), Triple(16, 16, 'u'), Triple(17, 16, 'u'), Triple(18, 16, 'u'), Triple(19, 16, 'O'), Triple(8, 17, 'r'), Triple(9, 17, 'a'), Triple(10, 17, 'a'), Triple(11, 17, 'a'), Triple(15, 17, 'a'), Triple(16, 17, 'a'), Triple(17, 17, 'a'), Triple(18, 17, 'a'), Triple(19, 17, 'r'), Triple(8, 18, 'Q'), Triple(9, 18, 'R'), Triple(10, 18, 'S'), Triple(11, 18, 'R'), Triple(12, 18, 'T'), Triple(13, 18, 'T'), Triple(14, 18, 'T'), Triple(15, 18, 'T'), Triple(16, 18, 'R'), Triple(17, 18, 'S'), Triple(18, 18, 'R'), Triple(19, 18, 'Q'), Triple(8, 19, 'U'), Triple(9, 19, 'V'), Triple(10, 19, 'V'), Triple(11, 19, 'V'), Triple(12, 19, 'W'), Triple(13, 19, 'W'), Triple(14, 19, 'W'), Triple(15, 19, 'W'), Triple(16, 19, 'V'), Triple(17, 19, 'V'), Triple(18, 19, 'V'), Triple(19, 19, 'U'), Triple(8, 20, 'X'), Triple(9, 20, 'X'), Triple(10, 20, 'T'), Triple(11, 20, 'T'), Triple(12, 20, 'T'), Triple(13, 20, 'Y'), Triple(14, 20, 'Z'), Triple(15, 20, 'T'), Triple(16, 20, 'T'), Triple(17, 20, 'X'), Triple(18, 20, 'X'), Triple(19, 20, 'X'), Triple(10, 21, '5'), Triple(11, 21, '5'), Triple(12, 21, '5'), Triple(13, 21, '6'), Triple(14, 21, '5'), Triple(15, 21, '5'), Triple(16, 21, '5'), Triple(9, 22, '5'), Triple(10, 22, '6'), Triple(11, 22, '6'), Triple(12, 22, '7'), Triple(13, 22, '5'), Triple(14, 22, '8'), Triple(15, 22, '8'), Triple(16, 22, '8'), Triple(17, 22, '5'), Triple(8, 23, '5'), Triple(9, 23, '6'), Triple(10, 23, '6'), Triple(11, 23, '6'), Triple(12, 23, '6'), Triple(13, 23, '8'), Triple(14, 23, '6'), Triple(15, 23, '6'), Triple(16, 23, '6'), Triple(17, 23, '7'), Triple(18, 23, '5'), Triple(6, 24, 'a'), Triple(9, 24, '6'), Triple(10, 24, '6'), Triple(11, 24, '6'), Triple(12, 24, '6'), Triple(13, 24, '6'), Triple(14, 24, '6'), Triple(15, 24, '6'), Triple(16, 24, '6'), Triple(17, 24, '7'), Triple(18, 24, 'a'), Triple(21, 24, 'P'), Triple(5, 25, 'a'), Triple(6, 25, 'n'), Triple(7, 25, 's'), Triple(9, 25, 'a'), Triple(10, 25, '6'), Triple(11, 25, '6'), Triple(12, 25, '6'), Triple(13, 25, '6'), Triple(14, 25, '6'), Triple(15, 25, '6'), Triple(16, 25, '7'), Triple(17, 25, 'a'), Triple(18, 25, 'n'), Triple(19, 25, 's'), Triple(21, 25, 'a'), Triple(22, 25, '4'), Triple(6, 26, 'n'), Triple(7, 26, 's'), Triple(9, 26, 'a'), Triple(10, 26, '6'), Triple(11, 26, '6'), Triple(12, 26, '6'), Triple(13, 26, '6'), Triple(14, 26, '6'), Triple(15, 26, '6'), Triple(16, 26, '7'), Triple(18, 26, 'n'), Triple(19, 26, 's'), Triple(21, 26, 'a'), Triple(6, 27, 'a'), Triple(10, 27, '5'), Triple(11, 27, '5'), Triple(12, 27, '5'), Triple(13, 27, '5'), Triple(14, 27, '5'), Triple(15, 27, '5'), Triple(16, 27, '5'), Triple(18, 27, 'a')),
        sleepBody = arrayOf(
            "...............................",
            "...............................",
            "...............................",
            "...............................",
            "...............................",
            "..........aa.....aaa...........",
            ".........abba...abbba..........",
            "...cc...abbdea.aeedbba....cc...",
            "...ccc.affejjeaaejjeffa..ccc...",
            "...hccaffebbbbbbbbbbbeffacch...",
            "....haffebbbeebbeebbbbeffah....",
            ".....afebbbdbebbeddbbbbefa.....",
            "....affibbgebkjjkkeggbbiffa....",
            "....afibbgekejjjjjkeegbbifa....",
            "...abbieegkjeffjjbkjkgeeibba...",
            "...abieegebjjefjjbjkbegeeiba...",
            "..abbeeegfbjfffjjbffbfgeeebba..",
            "..abbigegbeffffffebbebgegibba..",
            "..abeiggbbebbbbbbebbebbggieba..",
            "..aeeiggbenebbbbenebnebggieea..",
            ".aeeeigiennneeeennnenneigieeea.",
            ".aeeepgiessssssssssebgigpeeea..",
            ".aeegpgtnnnasssannnntipgpeeea..",
            ".agegpgtaaaasssaaaaatibgpeegga."
        ),
        sleepLegs = arrayOf(
            ".agggaaasssssssssssstaaaiaggga.",
            "aggeanssasssEEEsssssanssaaaegga",
            "aaaaanssaAAAAAAAAAAAanssaaaaaaa",
            ".....aaa.............aaa......."
        )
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
            petCells = a.pet,
            sleepBody = a.sleepBody,
            sleepLegs = a.sleepLegs,
            phrases = mapOf(
            "hello" to listOf(
                "Привет, милый!", "Ты пришёл! Я скучала", "О, это ты! Как хорошо", "Привет! Я Шунька"
            ),
            "idle" to listOf(
                "Не забудь попить воды", "Осанка! Выпрями спину", "Ты молодец!", "Я рядом, если что",
                "Как твой день, милый?", "Улыбнись, тебе идёт", "Ты сегодня ел? Не сиди голодным",
                "Давай чуть отдохнём?", "Тут уютно, мне нравится", "Скучала по тебе",
                "О чём думаешь?", "Мне нравится сидеть у тебя на экране",
                "Ты сегодня очень хорошо выглядишь", "Я за тобой присматриваю",
                "Я бы сейчас съела бутерброд с салом", "Сало с чесноком — вот это любовь",
                "Не называй меня «сало» вслух… ладно, называй", "Чёрный хлеб, сало и покой",
                "Тише… слышу запах сала"
            ),
            "night" to listOf(
                "Ты вообще спать собираешься, милый?", "Ночь на дворе, а мы тут сидим",
                "Экран светит прямо в глаза…", "Пора баиньки, пойдём спать?", "Ещё одно видео и спать, да?"
            ),
            "ny" to listOf(
                "До Нового года рукой подать!", "Хочу ёлочку и мандарин", "Загадай желание, милый",
                "Новый год — время чудес", "Мне бы подарок под ёлочку"
            ),
            "tap" to listOf("Ой!", "Эй!", "Чего тебе, милый?", "Щекотно!", "Хи!", "Я тут!"),
            "annoyed" to listOf(
                "Хватит тыкать, а то обижусь!", "Всё, я обиделась", "Ещё раз ткнёшь — и я надуюсь"
            ),
            "pet" to listOf(
                "Мрр… приятно", "Ещё чуть-чуть…", "Хи-хи", "Мне так хорошо", "Ты самый лучший", "Не останавливайся ♥"
            ),
            "jump" to listOf("Хоп!", "Йе!", "Ура!", "Выше, выше!"),
            "feed" to listOf("Ой, это мне?", "Что-то вкусное!", "Правда мне? Спасибо!"),
            "eat" to listOf("Ням-ням!", "Вкусно!", "Хрум… я счастлива", "Ещё кусочек!", "Мммм, объедение"),
            "full" to listOf("Больше не влезет…", "Объелась, но не жалею", "Ох, я теперь круглая"),
            "spit" to listOf(
                "Возвращаю! Но неохотно", "Тьфу, подавилась!", "Забирай, пока не передумала", "Ой, прости!"
            ),
            "wake" to listOf("А? Я не спала!", "Я просто медитировала", "*зевает*", "Ты вернулся!"),
            "sleepy" to listOf(
                "Засыпаю думая о тебе...", "Спокойной ночи, милый…", "Глазки слипаются…"
            ),
            "sleeptalk" to listOf(
                "Мм… милый…", "Ещё пять минуточек…", "Не уходи…", "Ты такой тёплый…", "*сопит*"
            ),
            "drag" to listOf(
                "Ааа! Не упусти меня, милый", "Поставь меня на место", "Куда мы идём?", "Держи крепче!"
            ),
            "drop" to listOf(
                "Тут лучше. Мне нравится!", "Спасибо, милый!", "Здесь уютно!", "Хорошее местечко"
            ),
            "throw" to listOf("Уиии!", "Я лечу!", "Ваааа! Поймай меня!", "Только не урони!"),
            "land_hard" to listOf(
                "Ай!", "Больно!", "Ох… это было смело", "Приземлилась… не очень мягко"
            ),
            "slide" to listOf("Вииии!", "Я съезжаю!", "Держите меня!", "Наклоняешь, да?"),
            "shake" to listOf("Землетрясение!", "Аааа!", "Хватит трясти!", "Голова закружится!"),
            "dizzy" to listOf("Всё кружится…", "@_@", "Где я?", "Звёздочки…"),
            "hang" to listOf(
                "Вишу, ловлю сигнал!", "Тут воздушно", "Держусь изо всех сил!", "Только не отпускай"
            ),
            "release" to listOf("Сорвалась!", "Ух!", "Падаю!"),
            "battery_low" to listOf(
                "Заряд на нуле… покорми телефон, милый", "Мне плохо без зарядки…",
                "Подключи зарядку, пожалуйста"
            ),
            "charge_on" to listOf("Ммм, энергия!", "Заряжаемся!", "Спасибо, милый"),
            "charge_off" to listOf("Отключили… а было приятно", "Я только вошла во вкус"),
            "app_telegram" to listOf(
                "О! Снова этот чат!", "Опять Телеграм, милый?", "Что там у тебя в Телеграме?"
            ),
            "app_telegram_chat" to listOf(
                "Это снова %s?", "Опять %s! Они тебе дороже меня?", "%s? Ты там часто пропадаешь"
            ),
            "app_telegram_new" to listOf(
                "О, новый чат — %s! Интересно, кто это", "%s… а я про них ещё не знаю"
            ),
            "app_messenger" to listOf(
                "Опять с кем-то переписываешься?", "Кто тебе пишет, милый?", "Только не забывай про меня"
            ),
            "app_video" to listOf(
                "Мне нравится это видео!", "Ой, давай досмотрим вместе!", "Хорошее видео, милый"
            ),
            "app_video_bored" to listOf(
                "Скукотища, переключай!", "Ну сколько можно это смотреть?", "Давай найдём что-нибудь поинтереснее"
            ),
            "app_social" to listOf(
                "Опять листаешь ленту? А я тут!", "Лайк мне поставь, милый", "Что нового в мире?"
            ),
            "app_browser" to listOf(
                "Что ищем, милый?", "Ищешь что-то про меня?", "Интернет — это бесконечно…"
            ),
            "app_music" to listOf(
                "Какая хорошая песня!", "Давай потанцуем!", "Мне нравится, включи погромче"
            ),
            "close_warn" to listOf(
                "Ты совсем про меня забыл! Закрываю это!", "Всё, моё терпение кончилось, милый!", "Сейчас я это выключу!"
            ),
            "close_done" to listOf(
                "Вот так! Теперь смотри на меня", "Закрыла! Хватит про меня забывать", "Готово! Теперь ты мой"
            ),
            "close_fail" to listOf(
                "Не получается… дай мне доступ к экрану", "Милый, включи мне доступ в настройках"
            ),
            "ask_pet" to listOf(
                "Погладь меня милый!", "Хочу, чтобы меня погладили!", "Зажми меня пальцем… пожалуйста?"
            ),
            "ask_carry" to listOf(
                "Возьми меня на руки!", "Перенеси меня куда-нибудь!", "Хочу посмотреть на другой уголок"
            ),
            "neglected" to listOf(
                "Ты совсем про меня забыл! Дурак!", "Эй! Я тут вообще-то!", "Обо мне все забыли…"
            )
            )
        )
    }
}
