# NAWASHEF (`nawachif`) — Release Notes

## Version 3.0 Production Redesign & Feature Release

### Highlights
- **New Branded Launch & Smoother Onboarding**:
  - Added the animated `nawachif` dark navy launch screen (`SplashScreen`).
  - Redesigned dietary preference cards (`بحري / لحوم / نباتي / كيتو / صحي / متوازن`), enforced numeric-only entry for age/height/weight with Arabic-Indic digit support, and resolved post-onboarding redirect loops.
- **Unified 5-Tab Navigation & Floating Smart Cooking Assistant**:
  - Replaced the 4-tab layout with 5 persistent bottom pill tabs: **Home**, **My Performance**, **Scanner**, **Community**, and **Profile**.
  - Introduced the single floating **Shifo Chef-Hat FAB** opening the translucent **Smart Cooking Assistant** overlay for instant ingredient prep, cooking mode launch, cooking-time AI Q&A, and meal logging.
- **Redesigned Home, Recipe Details & Interactive Cooking Mode**:
  - New curved featured recipe hero, instant search pill, allergy-filtered **Suggestions For You** grid, and **Trending This Week** carousel.
  - Upgraded recipe detail sheets with `1x–4x` serving multipliers, allergen alerts, Firestore community star ratings/reviews, and step-by-step **Interactive Cooking Mode** with per-step countdown timers and contextual Shifo help.
- **Dedicated Profile Showcase & Standalone Settings**:
  - Profile now highlights verified status (`ACTIVE` Premium subscribers), follower/following/recipe counters, and **Posts / Photos** tabs, with a top Settings gear linking to the standalone **Settings** screen (Account, Privacy & AI Consent, Preferences, PayTabs Billing, Theme/Language/Motion, JSON Export, Account Deletion, Sign Out).
- **AI Scanner Upgrade & 24h Quota Protection**:
  - Dark viewfinder UI with corner brackets, Mode A ingredient detection with editable confirmation chips and tailored recipe matching, Mode B confidence warnings, Mode C Nutrition Label OCR, and server-enforced **1 free scan every 24 hours** (unlimited for active Premium; failed scans never consume free quota).
- **Community Reposts & Performance + Health Connect**:
  - Added **Trending / Latest / Following** filters, **Repost** attribution & counters, and native Android sharing in Community.
  - Added **Nutrition / Physical Activity** dual tabs in **My Performance** with real **Android Health Connect** sync for today's steps, active calories, and exercise minutes.
