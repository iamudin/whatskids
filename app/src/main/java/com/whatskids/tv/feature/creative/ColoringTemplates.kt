package com.whatskids.tv.feature.creative

import com.whatskids.tv.domain.model.CatalogId

/** Sisi bidang gambar tempat semua jalur di bawah dibuat. */
internal const val TEMPLATE_SIZE = 96f

/** [regions] bisa diwarnai dan digambar berurutan; [details] hanya garis hiasan. */
internal class ColoringTemplate(val regions: List<String>, val details: List<String> = emptyList())

internal val coloringTemplates: Map<CatalogId, ColoringTemplate> = mapOf(
    CatalogId.COLOR_FISH to ColoringTemplate(
        regions = listOf(
            "M64,48l26,-22v44z",
            "M6,48q14,-28 38,-28q20,0 30,28q-10,28 -30,28q-24,0 -38,-28z",
            "M34,21q12,27 0,54q-10,0 -18,-10q-6,-7 -10,-17q4,-10 10,-17q8,-10 18,-10z",
            "M15,43a6,6 0 1,0 12,0a6,6 0 1,0 -12,0z",
            "M44,20q4,-14 18,-14q2,12 -4,20q-6,-5 -14,-6z",
            "M44,76q4,12 16,12q3,-10 -2,-17q-6,4 -14,5z",
        ),
        details = listOf(
            "M50,34q6,14 0,28M60,38q4,10 0,20",
            "M12,55q5,3 9,1",
        ),
    ),
    CatalogId.COLOR_HOUSE to ColoringTemplate(
        regions = listOf(
            "M4,82h88v10h-88z",
            "M18,46h60v36h-60z",
            "M48,12l42,36h-84z",
            "M41,58h16v24h-16z",
            "M23,54h12v12h-12z",
            "M61,54h12v12h-12z",
            "M66,28v-18h10v26z",
        ),
        details = listOf(
            "M29,54v12M23,60h12M67,54v12M61,60h12",
        ),
    ),
    CatalogId.COLOR_CAR to ColoringTemplate(
        regions = listOf(
            "M6,70v-18q0,-7 9,-8l12,-2l10,-18q2,-3 6,-3h20q5,0 7,4l9,17q13,2 13,11v17z",
            "M35,42l8,-13h7v13z",
            "M56,42v-13h8l7,13z",
            "M15,72a12,12 0 1,0 24,0a12,12 0 1,0 -24,0z",
            "M57,72a12,12 0 1,0 24,0a12,12 0 1,0 -24,0z",
            "M22,72a5,5 0 1,0 10,0a5,5 0 1,0 -10,0z",
            "M64,72a5,5 0 1,0 10,0a5,5 0 1,0 -10,0z",
            "M82,50h9v8h-9z",
        ),
        details = listOf(
            "M53,46v20",
        ),
    ),
    CatalogId.COLOR_FLOWER to ColoringTemplate(
        regions = listOf(
            "M44,54h8v38h-8z",
            "M44,80q-22,2 -26,-16q20,-4 26,10z",
            "M52,76q4,-18 26,-16q-2,18 -26,20z",
            "M37,17a11,11 0 1,0 22,0a11,11 0 1,0 -22,0z",
            "M56,31a11,11 0 1,0 22,0a11,11 0 1,0 -22,0z",
            "M49,53a11,11 0 1,0 22,0a11,11 0 1,0 -22,0z",
            "M25,53a11,11 0 1,0 22,0a11,11 0 1,0 -22,0z",
            "M18,31a11,11 0 1,0 22,0a11,11 0 1,0 -22,0z",
            "M37,36a11,11 0 1,0 22,0a11,11 0 1,0 -22,0z",
        ),
    ),
    CatalogId.COLOR_BUTTERFLY to ColoringTemplate(
        regions = listOf(
            "M44,40q-10,-30 -32,-26q-14,6 -4,26q10,14 36,8z",
            "M52,40q10,-30 32,-26q14,6 4,26q-10,14 -36,8z",
            "M44,50q-26,0 -28,18q0,16 14,14q14,-6 14,-24z",
            "M52,50q26,0 28,18q0,16 -14,14q-14,-6 -14,-24z",
            "M18,30a6,6 0 1,0 12,0a6,6 0 1,0 -12,0z",
            "M66,30a6,6 0 1,0 12,0a6,6 0 1,0 -12,0z",
            "M24,68a5,5 0 1,0 10,0a5,5 0 1,0 -10,0z",
            "M62,68a5,5 0 1,0 10,0a5,5 0 1,0 -10,0z",
            "M43,54a5,27 0 1,0 10,0a5,27 0 1,0 -10,0z",
        ),
        details = listOf(
            "M46,28q-4,-14 -12,-16M50,28q4,-14 12,-16",
        ),
    ),
    CatalogId.COLOR_ROCKET to ColoringTemplate(
        regions = listOf(
            "M48,4q20,18 20,44v18h-40v-18q0,-26 20,-44z",
            "M48,4q12,11 17,26h-34q5,-15 17,-26z",
            "M40,44a8,8 0 1,0 16,0a8,8 0 1,0 -16,0z",
            "M28,46l-14,16v18l14,-10z",
            "M68,46l14,16v18l-14,-10z",
            "M36,66h24v8h-24z",
            "M38,74h20q0,10 -10,20q-10,-10 -10,-20z",
        ),
    ),
)
