private fun openFragmentForRoute(route: String) {
        val fragment = when (route) {
            "THEMES" -> SectionFragment.newInstance(
                getString(R.string.title_themes),
                getString(R.string.subtitle_themes),
                "THEMES"
            )
            "AI_CHAT" -> SectionFragment.newInstance(
                getString(R.string.title_ai),
                getString(R.string.subtitle_ai),
                "AI_CHAT"
            )
            "CLOUD" -> SectionFragment.newInstance(
                getString(R.string.title_cloud),
                getString(R.string.subtitle_cloud),
                "CLOUD"
            )
            "SETTINGS" -> SectionFragment.newInstance(
                getString(R.string.title_settings),
                getString(R.string.subtitle_settings),
                "SETTINGS"
            )
            else -> SectionFragment.newInstance(
                getString(R.string.app_name),
                getString(R.string.subtitle_themes),
                "THEMES"
            )
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.contentFrame, fragment)
            .commit()
    }
