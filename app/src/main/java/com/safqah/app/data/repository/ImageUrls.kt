package com.safqah.app.data.repository

/**
 * صور المزادات من Unsplash، وكلها تحت ترخيص Unsplash المجاني (استخدام مجاني
 * حتى في المشاريع التجارية، ومش لازم تنسب الصورة).
 *
 * الصور بتتحمل من الإنترنت. لو النت قطع أو الرابط وقع، كل شاشة بتعرض الصورة
 * الرمادية المدمجة في res/drawable (ph_car / ph_villa / ph_watch ...) بدل
 * مربع فاضي.
 *
 * عشان تحط صورك: بدّل الرابط هنا بأي رابط صورة تانية، أو حط صورك في
 * res/drawable وغيّر القيمة لاسم الصورة.
 */
object ImageUrls {
    const val PORSCHE = "https://images.unsplash.com/photo-1758563920482-6ddabc57b6e9?w=1200&q=80&fm=jpg&fit=crop"
    const val VILLA = "https://images.unsplash.com/photo-1653668428003-22428ea09cc4?w=1200&q=80&fm=jpg&fit=crop"
    const val ROLEX = "https://images.unsplash.com/photo-1605143185597-9fe1a8065fbb?w=1200&q=80&fm=jpg&fit=crop"
    const val PORSCHE_ROOM = "https://images.unsplash.com/photo-1635618691786-1f4214e7f334?w=1200&q=80&fm=jpg&fit=crop"
    const val VILLA_DETAILS = "https://images.unsplash.com/photo-1723641304209-c0c3a761e960?w=1200&q=80&fm=jpg&fit=crop"
    const val PORSCHE_SHOWROOM = "https://images.unsplash.com/photo-1667321674332-3e54e2df9de7?w=1200&q=80&fm=jpg&fit=crop"
    const val ROLEX_BLACK = "https://images.unsplash.com/photo-1674208898026-3bca85c5b484?w=1200&q=80&fm=jpg&fit=crop"
    const val JEWELRY = "https://images.unsplash.com/photo-1561828995-aa79a2db86dd?w=1200&q=80&fm=jpg&fit=crop"
}
