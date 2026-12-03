package com.example.data

import com.example.R

object StudioCatalog {
    const val BRAND_NAME = "SK PHOTOGRAPHY"
    const val OWNER_NAME = "Sunil Nawhare"
    const val OWNER_MOBILE = "9359827107"
    const val OWNER_MOBILE_INTL = "919359827107"
    const val OWNER_EMAIL = "sunil.1222nawhare@gmail.com"
    const val ALBUM_SHEET_PRICE_INR = 600

    const val DEFAULT_ADDRESS_LINE = "SK Photography Studio (Tap Update to set exact street address)"
    const val DEFAULT_CITY = "Maharashtra, India"
    const val DEFAULT_MAPS_QUERY = "SK Photography Studio"
    const val DEFAULT_STUDIO_HOURS = "Mon – Sun · 10:00 AM – 9:00 PM"

    val CLOUD_GALLERY_CATEGORIES = listOf(
        "NT Album",
        "Karizma Album",
        "Album Design",
        "Portfolio",
        "Modeling",
        "Parties",
        "Wedding",
        "Pre-Wedding"
    )

    val GALLERY_FILTER_TABS = listOf(
        "All",
        "Album Samples",
        "Wedding",
        "Pre-Wedding",
        "Portfolio",
        "Modeling",
        "Parties"
    )

    val services: List<PhotographyService> = listOf(
        PhotographyService(
            id = "nt_album",
            title = "NT Album Photography",
            shortTitle = "NT Album",
            galleryCategory = "Album Samples",
            tagline = "Non-Tearable Archival Velvet & Matte Luxury Spreads",
            description = "Water-resistant, non-tearable panoramic NT album photography and binding crafted for generations. Engineered with ultra-rich pigment color accuracy, seamless lay-flat spreads, and bespoke embossed covers.",
            highlights = listOf("Non-Tearable Sheets", "180° Lay-Flat Binding", "₹600 / Sheet"),
            imageRes = R.drawable.img_nt_album_design_1796285373290,
            priceNote = "₹600 / sheet design & print"
        ),
        PhotographyService(
            id = "karizma_album",
            title = "Karizma Album Photography",
            shortTitle = "Karizma Album",
            galleryCategory = "Album Samples",
            tagline = "Signature Heavy-Board Glossy & Metallic Panorama Albums",
            description = "Our iconic Karizma albums pair thick rigid archival boards with luminous metallic and silk finishes, gilded page edges, and custom luxury presentation boxes worthy of royal wedding memories.",
            highlights = listOf("Metallic & Velvet Finish", "Rigid Gilded Pages", "₹600 / Sheet"),
            imageRes = R.drawable.img_karizma_album_1796285327818,
            priceNote = "₹600 / sheet design & print"
        ),
        PhotographyService(
            id = "album_design_printing",
            title = "Album Design & Printing",
            shortTitle = "Album Design",
            galleryCategory = "Album Samples",
            tagline = "Bespoke Editorial Page Layouts & Color-Calibrated Printing",
            description = "End-to-end creative retouching, storytelling layout composition, and pro-lab printing. Send us your raw event photos or pair with our shoot packages for museum-grade album sheets at transparent pricing.",
            highlights = listOf("Custom Storytelling Layouts", "Pro Color Grading", "₹600 / Sheet"),
            imageRes = R.drawable.img_nt_album_design_1796285373290,
            priceNote = "₹600 per sheet"
        ),
        PhotographyService(
            id = "portfolio_photography",
            title = "Portfolio Photography",
            shortTitle = "Portfolio",
            galleryCategory = "Portfolio",
            tagline = "Distinctive Actor, Executive & Creative Lookbooks",
            description = "Sculpted studio and on-location portraits designed to make casting directors, agencies, and brands take notice. Includes lighting direction, wardrobe styling guidance, and high-end skin retouching.",
            highlights = listOf("Studio & Outdoor Sets", "Editorial Retouching", "High-Res Prints & Digital"),
            imageRes = R.drawable.img_modeling_studio_1796285374412,
            priceNote = "Custom portfolio packages"
        ),
        PhotographyService(
            id = "modeling_photography",
            title = "Modeling Photography",
            shortTitle = "Modeling",
            galleryCategory = "Modeling",
            tagline = "High-Fashion Magazine Lighting & Runway Lookbooks",
            description = "Dramatic Rembrandt and beauty lighting engineered for fashion models, designer campaigns, and jewelry showcases. Crisp medium-format clarity with luxury editorial color grading.",
            highlights = listOf("Fashion Rim Lighting", "Multi-Look Studio Shoot", "Comp-Card Ready"),
            imageRes = R.drawable.img_modeling_studio_1796285374412,
            priceNote = "Book bespoke fashion shoot"
        ),
        PhotographyService(
            id = "parties_photography",
            title = "Parties Photography",
            shortTitle = "Parties",
            galleryCategory = "Parties",
            tagline = "Vibrant Sangeet, Birthday, Anniversary & Gala Coverage",
            description = "Dynamic low-light candid and stage photography that captures every toast, dance performance, and sparkling celebration moment with warm cinematic energy.",
            highlights = listOf("Candid & Stage Coverage", "Low-Light Mastery", "Fast Highlight Delivery"),
            imageRes = R.drawable.img_party_celebration_1796285371531,
            priceNote = "Hourly & full-event coverage"
        ),
        PhotographyService(
            id = "wedding_photography",
            title = "Wedding Photography",
            shortTitle = "Wedding",
            galleryCategory = "Wedding",
            tagline = "Royal Traditional & Candid Wedding Storytelling",
            description = "Complete multi-day wedding documentation from Haldi and Mehndi to Pheras and Grand Reception. Blending timeless royal portraiture with raw, emotional candid storytelling.",
            highlights = listOf("Candid + Traditional", "Bridal Royal Portraits", "Luxury Album Ready"),
            imageRes = R.drawable.img_wedding_hero_1796285324339,
            priceNote = "Full wedding collections"
        ),
        PhotographyService(
            id = "pre_wedding_photography",
            title = "Pre-Wedding Photography",
            shortTitle = "Pre-Wedding",
            galleryCategory = "Pre-Wedding",
            tagline = "Cinematic Golden-Hour Destination Couple Shoots",
            description = "Romantic, magazine-inspired couple sessions across heritage palaces, nature trails, or studio sets. Concept planning, pose direction, and dreamy golden-hour color toning.",
            highlights = listOf("Concept & Location Styling", "Golden-Hour Cinematography", "Save-The-Date Prints"),
            imageRes = R.drawable.img_prewedding_romance_1796285325639,
            priceNote = "Half-day & destination shoots"
        )
    )

    val curatedShowcasePhotos: List<ShowcasePhoto> = listOf(
        ShowcasePhoto(
            id = "curated_wedding_1",
            title = "Royal Palace Twilight",
            category = "Wedding",
            galleryFilter = "Wedding",
            subtitle = "Grand chandelier couture wedding portrait",
            imageRes = R.drawable.img_wedding_hero_1796285324339
        ),
        ShowcasePhoto(
            id = "curated_karizma_1",
            title = "Karizma Gilded Spread",
            category = "Karizma Album",
            galleryFilter = "Album Samples",
            subtitle = "Lay-flat metallic panoramic wedding album · ₹600/sheet",
            imageRes = R.drawable.img_karizma_album_1796285327818
        ),
        ShowcasePhoto(
            id = "curated_nt_1",
            title = "NT Fine Art Velvet Edition",
            category = "NT Album",
            galleryFilter = "Album Samples",
            subtitle = "Non-tearable archival velvet print & design · ₹600/sheet",
            imageRes = R.drawable.img_nt_album_design_1796285373290
        ),
        ShowcasePhoto(
            id = "curated_prewedding_1",
            title = "Golden Arch Romance",
            category = "Pre-Wedding",
            galleryFilter = "Pre-Wedding",
            subtitle = "Heritage twilight destination couple editorial",
            imageRes = R.drawable.img_prewedding_romance_1796285325639
        ),
        ShowcasePhoto(
            id = "curated_modeling_1",
            title = "Velvet Couture Editorial",
            category = "Modeling",
            galleryFilter = "Modeling",
            subtitle = "Sculpted golden rim-light fashion studio session",
            imageRes = R.drawable.img_modeling_studio_1796285374412
        ),
        ShowcasePhoto(
            id = "curated_portfolio_1",
            title = "Signature Studio Lookbook",
            category = "Portfolio",
            galleryFilter = "Portfolio",
            subtitle = "Actor & creative talent studio portrait series",
            imageRes = R.drawable.img_modeling_studio_1796285374412
        ),
        ShowcasePhoto(
            id = "curated_party_1",
            title = "Starlight Sangeet & Gala",
            category = "Parties",
            galleryFilter = "Parties",
            subtitle = "Candid golden bokeh celebration & dance floor story",
            imageRes = R.drawable.img_party_celebration_1796285371531
        ),
        ShowcasePhoto(
            id = "curated_album_design_1",
            title = "Bespoke Proofing & Layout",
            category = "Album Design",
            galleryFilter = "Album Samples",
            subtitle = "Color-calibrated spreads crafted at SK Photography",
            imageRes = R.drawable.img_nt_album_design_1796285373290
        )
    )

    fun mapCategoryToFilter(category: String): String = when (category) {
        "NT Album", "Karizma Album", "Album Design", "Album Samples" -> "Album Samples"
        "Wedding" -> "Wedding"
        "Pre-Wedding" -> "Pre-Wedding"
        "Portfolio" -> "Portfolio"
        "Modeling" -> "Modeling"
        "Parties" -> "Parties"
        else -> "All"
    }
}
