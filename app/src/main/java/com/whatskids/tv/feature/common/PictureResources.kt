package com.whatskids.tv.feature.common

import androidx.annotation.DrawableRes
import com.whatskids.tv.R
import com.whatskids.tv.domain.model.PictureId

@DrawableRes
fun PictureId.drawable(): Int = when (this) {
    PictureId.CAT -> R.drawable.ic_avatar_cat
    PictureId.DOG -> R.drawable.ic_pic_dog
    PictureId.COW -> R.drawable.ic_pic_cow
    PictureId.ROOSTER -> R.drawable.ic_pic_rooster
    PictureId.DUCK -> R.drawable.ic_pic_duck
    PictureId.SHEEP -> R.drawable.ic_pic_sheep
    PictureId.ELEPHANT -> R.drawable.ic_pic_elephant
    PictureId.LION -> R.drawable.ic_pic_lion
    PictureId.RABBIT -> R.drawable.ic_avatar_rabbit
    PictureId.FISH -> R.drawable.ic_pic_fish
    PictureId.BIRD -> R.drawable.ic_pic_bird
    PictureId.FROG -> R.drawable.ic_avatar_frog
    PictureId.PANDA -> R.drawable.ic_avatar_panda
    PictureId.SNAKE -> R.drawable.ic_pic_snake
    PictureId.ZEBRA -> R.drawable.ic_pic_zebra
    PictureId.APPLE -> R.drawable.ic_topic_objects
    PictureId.ORANGE -> R.drawable.ic_pic_orange
    PictureId.PINEAPPLE -> R.drawable.ic_pic_pineapple
    PictureId.GRAPES -> R.drawable.ic_pic_grapes
    PictureId.CARROT -> R.drawable.ic_pic_carrot
    PictureId.ICE_CREAM -> R.drawable.ic_pic_ice_cream
    PictureId.JUICE -> R.drawable.ic_pic_juice
    PictureId.BALL -> R.drawable.ic_section_activities
    PictureId.BOOK -> R.drawable.ic_section_learning
    PictureId.HAT -> R.drawable.ic_pic_hat
    PictureId.SHOE -> R.drawable.ic_pic_shoe
    PictureId.CHAIR -> R.drawable.ic_pic_chair
    PictureId.SPOON -> R.drawable.ic_pic_spoon
    PictureId.CUP -> R.drawable.ic_pic_cup
    PictureId.UMBRELLA -> R.drawable.ic_pic_umbrella
    PictureId.LAMP -> R.drawable.ic_pic_lamp
    PictureId.HOUSE -> R.drawable.ic_pic_house
    PictureId.PHOTO -> R.drawable.ic_pic_photo
    PictureId.VASE -> R.drawable.ic_pic_vase
    PictureId.KEY -> R.drawable.ic_pic_key
    PictureId.XYLOPHONE -> R.drawable.ic_pic_xylophone
    PictureId.YOYO -> R.drawable.ic_pic_yoyo
    PictureId.WAVE -> R.drawable.ic_pic_wave
    PictureId.MOON -> R.drawable.ic_pic_moon
    PictureId.EYE -> R.drawable.ic_pic_eye
    PictureId.NOSE -> R.drawable.ic_pic_nose
    PictureId.MOUTH -> R.drawable.ic_pic_mouth
    PictureId.EAR -> R.drawable.ic_pic_ear
    PictureId.HAND -> R.drawable.ic_pic_hand
    PictureId.FOOT -> R.drawable.ic_pic_foot
    PictureId.TOOTH -> R.drawable.ic_habit_brush_teeth
    PictureId.HAIR -> R.drawable.ic_pic_hair
    PictureId.CAR -> R.drawable.ic_pic_car
    PictureId.BUS -> R.drawable.ic_pic_bus
    PictureId.BICYCLE -> R.drawable.ic_pic_bicycle
    PictureId.MOTORCYCLE -> R.drawable.ic_pic_motorcycle
    PictureId.TRAIN -> R.drawable.ic_pic_train
    PictureId.SHIP -> R.drawable.ic_pic_ship
    PictureId.PLANE -> R.drawable.ic_pic_plane
    PictureId.TRUCK -> R.drawable.ic_pic_truck
    PictureId.FOX -> R.drawable.ic_avatar_fox
    PictureId.CHICK -> R.drawable.ic_avatar_chick
    PictureId.TREE -> R.drawable.ic_tree
    PictureId.SUN -> R.drawable.ic_sun
    PictureId.WATER_DROP -> R.drawable.ic_habit_wash_hands
    PictureId.TOY_BOX -> R.drawable.ic_habit_tidy_toys
    PictureId.BED -> R.drawable.ic_habit_make_bed
    PictureId.GIFT -> R.drawable.ic_habit_share
    PictureId.POLITE_WORDS -> R.drawable.ic_habit_polite_words
    PictureId.TOOTHBRUSH -> R.drawable.ic_toothbrush
    PictureId.SOAP -> R.drawable.ic_soap
    PictureId.CIRCLE -> R.drawable.ic_shape_circle
    PictureId.SQUARE -> R.drawable.ic_shape_square
    PictureId.TRIANGLE -> R.drawable.ic_shape_triangle
    PictureId.RECTANGLE -> R.drawable.ic_shape_rectangle
    PictureId.OVAL -> R.drawable.ic_shape_oval
    PictureId.DIAMOND -> R.drawable.ic_shape_diamond
    PictureId.STAR -> R.drawable.ic_shape_star
    PictureId.HEART -> R.drawable.ic_shape_heart
}
