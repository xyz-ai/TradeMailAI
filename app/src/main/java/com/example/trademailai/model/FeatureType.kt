package com.example.trademailai.model

enum class FeatureType(
    val routeName: String,
    val title: String,
    val buttonLabel: String,
) {
    COLD_EMAIL(
        routeName = "cold-email",
        title = "Cold Email",
        buttonLabel = "Cold Email",
    ),
    FOLLOW_UP_EMAIL(
        routeName = "follow-up-email",
        title = "Follow-up Email",
        buttonLabel = "Follow-up Email",
    ),
    REPLY_GENERATOR(
        routeName = "reply-generator",
        title = "Reply Generator",
        buttonLabel = "Reply Generator",
    );

    companion object {
        fun fromRouteName(value: String?): FeatureType? {
            return entries.firstOrNull { it.routeName == value }
        }
    }
}
