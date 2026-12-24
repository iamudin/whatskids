package com.whatskids.tv.data.local.content

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Lesson
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.domain.model.LessonVisual
import com.whatskids.tv.domain.model.LocalizedText
import com.whatskids.tv.domain.model.PictureId

internal fun pictureLessons(): List<Lesson> = listOf(
    Lesson(CatalogId.COLORS, colors),
    Lesson(CatalogId.SOUNDS, animalSounds),
    pictureLesson(
        CatalogId.SHAPES,
        listOf(
            PictureId.CIRCLE to LocalizedText("Lingkaran", "Circle"),
            PictureId.SQUARE to LocalizedText("Persegi", "Square"),
            PictureId.TRIANGLE to LocalizedText("Segitiga", "Triangle"),
            PictureId.RECTANGLE to LocalizedText("Persegi panjang", "Rectangle"),
            PictureId.STAR to LocalizedText("Bintang", "Star"),
            PictureId.HEART to LocalizedText("Hati", "Heart"),
            PictureId.OVAL to LocalizedText("Oval", "Oval"),
            PictureId.DIAMOND to LocalizedText("Belah ketupat", "Diamond"),
        ),
    ),
    pictureLesson(
        CatalogId.ANIMALS,
        listOf(
            PictureId.CAT to LocalizedText("Kucing", "Cat"),
            PictureId.DOG to LocalizedText("Anjing", "Dog"),
            PictureId.COW to LocalizedText("Sapi", "Cow"),
            PictureId.ROOSTER to LocalizedText("Ayam", "Chicken"),
            PictureId.DUCK to LocalizedText("Bebek", "Duck"),
            PictureId.SHEEP to LocalizedText("Domba", "Sheep"),
            PictureId.ELEPHANT to LocalizedText("Gajah", "Elephant"),
            PictureId.LION to LocalizedText("Singa", "Lion"),
            PictureId.RABBIT to LocalizedText("Kelinci", "Rabbit"),
            PictureId.FISH to LocalizedText("Ikan", "Fish"),
            PictureId.BIRD to LocalizedText("Burung", "Bird"),
            PictureId.FROG to LocalizedText("Katak", "Frog"),
        ),
    ),
    pictureLesson(
        CatalogId.OBJECTS,
        listOf(
            PictureId.BALL to LocalizedText("Bola", "Ball"),
            PictureId.BOOK to LocalizedText("Buku", "Book"),
            PictureId.HAT to LocalizedText("Topi", "Hat"),
            PictureId.SHOE to LocalizedText("Sepatu", "Shoe"),
            PictureId.CHAIR to LocalizedText("Kursi", "Chair"),
            PictureId.SPOON to LocalizedText("Sendok", "Spoon"),
            PictureId.CUP to LocalizedText("Cangkir", "Cup"),
            PictureId.UMBRELLA to LocalizedText("Payung", "Umbrella"),
            PictureId.LAMP to LocalizedText("Lampu", "Lamp"),
            PictureId.HOUSE to LocalizedText("Rumah", "House"),
        ),
    ),
    pictureLesson(
        CatalogId.BODY,
        listOf(
            PictureId.EYE to LocalizedText("Mata", "Eye"),
            PictureId.NOSE to LocalizedText("Hidung", "Nose"),
            PictureId.MOUTH to LocalizedText("Mulut", "Mouth"),
            PictureId.EAR to LocalizedText("Telinga", "Ear"),
            PictureId.HAIR to LocalizedText("Rambut", "Hair"),
            PictureId.TOOTH to LocalizedText("Gigi", "Tooth"),
            PictureId.HAND to LocalizedText("Tangan", "Hand"),
            PictureId.FOOT to LocalizedText("Kaki", "Foot"),
        ),
    ),
    pictureLesson(
        CatalogId.VEHICLES,
        listOf(
            PictureId.CAR to LocalizedText("Mobil", "Car"),
            PictureId.BUS to LocalizedText("Bus", "Bus"),
            PictureId.BICYCLE to LocalizedText("Sepeda", "Bicycle"),
            PictureId.MOTORCYCLE to LocalizedText("Motor", "Motorcycle"),
            PictureId.TRAIN to LocalizedText("Kereta api", "Train"),
            PictureId.TRUCK to LocalizedText("Truk", "Truck"),
            PictureId.SHIP to LocalizedText("Kapal", "Ship"),
            PictureId.PLANE to LocalizedText("Pesawat", "Plane"),
        ),
    ),
    pictureLesson(
        CatalogId.BASIC_LANGUAGE,
        listOf(
            PictureId.APPLE to LocalizedText("Apel", "Apple"),
            PictureId.CAT to LocalizedText("Kucing", "Cat"),
            PictureId.HOUSE to LocalizedText("Rumah", "House"),
            PictureId.BALL to LocalizedText("Bola", "Ball"),
            PictureId.FISH to LocalizedText("Ikan", "Fish"),
            PictureId.CAR to LocalizedText("Mobil", "Car"),
            PictureId.BOOK to LocalizedText("Buku", "Book"),
            PictureId.BIRD to LocalizedText("Burung", "Bird"),
            PictureId.HAND to LocalizedText("Tangan", "Hand"),
            PictureId.MOON to LocalizedText("Bulan", "Moon"),
        ),
        isBilingual = true,
    ),
)

private val colors = listOf(
    color("red", 0xFFF2443D, LocalizedText("Merah", "Red")),
    color("yellow", 0xFFFFD02E, LocalizedText("Kuning", "Yellow")),
    color("blue", 0xFF2F7BE8, LocalizedText("Biru", "Blue")),
    color("green", 0xFF2FAE5B, LocalizedText("Hijau", "Green")),
    color("orange", 0xFFFF8A1F, LocalizedText("Oranye", "Orange")),
    color("purple", 0xFF8B4FD9, LocalizedText("Ungu", "Purple")),
    color("pink", 0xFFFF8FBF, LocalizedText("Merah muda", "Pink")),
    color("brown", 0xFF8A5630, LocalizedText("Cokelat", "Brown")),
    color("black", 0xFF22242E, LocalizedText("Hitam", "Black")),
    color("white", 0xFFFFFFFF, LocalizedText("Putih", "White")),
)

/** Tiruan bunyi diucapkan narator. Rekaman asli bisa ditambahkan lewat folder assets/audio. */
private val animalSounds = listOf(
    animalSound(
        PictureId.CAT,
        LocalizedText("Kucing", "Cat"),
        LocalizedText("Meong", "Meow"),
    ),
    animalSound(
        PictureId.DOG,
        LocalizedText("Anjing", "Dog"),
        LocalizedText("Guk guk", "Woof woof"),
    ),
    animalSound(
        PictureId.COW,
        LocalizedText("Sapi", "Cow"),
        LocalizedText("Moo", "Moo"),
    ),
    animalSound(
        PictureId.ROOSTER,
        LocalizedText("Ayam jago", "Rooster"),
        LocalizedText("Kukuruyuk", "Cock-a-doodle-doo"),
    ),
    animalSound(
        PictureId.DUCK,
        LocalizedText("Bebek", "Duck"),
        LocalizedText("Kwek kwek", "Quack quack"),
    ),
    animalSound(
        PictureId.SHEEP,
        LocalizedText("Domba", "Sheep"),
        LocalizedText("Mbek", "Baa"),
    ),
    animalSound(
        PictureId.LION,
        LocalizedText("Singa", "Lion"),
        LocalizedText("Auum", "Roar"),
    ),
    animalSound(
        PictureId.BIRD,
        LocalizedText("Burung", "Bird"),
        LocalizedText("Cuit cuit", "Tweet tweet"),
    ),
    animalSound(
        PictureId.FROG,
        LocalizedText("Katak", "Frog"),
        LocalizedText("Krok krok", "Ribbit"),
    ),
)

private fun pictureLesson(
    topic: CatalogId,
    pictures: List<Pair<PictureId, LocalizedText>>,
    isBilingual: Boolean = false,
) = Lesson(
    topic = topic,
    items = pictures.map { (picture, name) ->
        LessonItem(
            id = picture.name.lowercase(),
            visual = LessonVisual.Picture(picture),
            title = name,
            speech = name,
            prompt = LocalizedText("Mana ${name.id.lowercase()}?", "Where is the ${name.en.lowercase()}?"),
        )
    },
    isBilingual = isBilingual,
)

private fun color(id: String, argb: Long, name: LocalizedText) = LessonItem(
    id = id,
    visual = LessonVisual.ColorBlob(argb),
    title = name,
    speech = name,
    prompt = LocalizedText("Mana warna ${name.id.lowercase()}?", "Which one is ${name.en.lowercase()}?"),
)

private fun animalSound(picture: PictureId, name: LocalizedText, sound: LocalizedText) = LessonItem(
    id = picture.name.lowercase(),
    visual = LessonVisual.Picture(picture),
    title = name,
    caption = LocalizedText("${sound.id}!", "${sound.en}!"),
    speech = LocalizedText("${name.id}. ${sound.id}!", "${name.en}. ${sound.en}!"),
    prompt = LocalizedText("Siapa yang berbunyi ${sound.id.lowercase()}?", "Who says ${sound.en.lowercase()}?"),
)
