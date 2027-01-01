## Materialbook - v2.0.0

<ins>**Changelog:**</ins>

> [!NOTE]
> As stated in the injected updater, I have not been hacked, neither have you. It's just the only tool in my arsenal to migrate people over to a version without .js scripts fetching. Quite ironic to use that exact feature for this purpose, I know.

> [!CAUTION]
> BREAKING: Support for Android 6, 7, and 7.1 was deprecated in https://github.com/eepiemi/Materialbook/commit/8465cf6a8cb61712fcc8ee4ce6b4b9a7fa113263.
>
> Reasons are outlined [here.](https://github.com/eepiemi/Materialbook/discussions/14#discussioncomment-20753416)
>
> TLDR; I am unable to test the app on those versions.

* Feature: Replace remote scripts fetching with an in-app updater. https://github.com/eepiemi/Materialbook/commit/dc5dc07972672cbc3035d42bd6df5f63b00dcb1b https://github.com/eepiemi/Materialbook/commit/7124933e582c596e145fb848f030646b7ce394f6
* Feature: Add settings for debugging. Debug builds only, for now. https://github.com/eepiemi/Materialbook/commit/dc5dc07972672cbc3035d42bd6df5f63b00dcb1b
* Feature: Add support for per-app language changing inside the Android settings page for Materialbook. https://github.com/eepiemi/Materialbook/commit/dc5dc07972672cbc3035d42bd6df5f63b00dcb1b
* Feature: Add predictive back animations to settings subpages. https://github.com/eepiemi/Materialbook/commit/51701e866ab98dd6d15228365e12d6b9da71d961
* Tweak: Update app icon. https://github.com/eepiemi/Materialbook/commit/f5c5d03a350652656e873cdcc95f84b72a8f069a
* Tweak: Split settings into subpages. https://github.com/eepiemi/Materialbook/commit/52acb086c4b90bcfa77ce7e04c3e2351a075d8b0
* Tweak: Shorten settings strings. https://github.com/eepiemi/Materialbook/commit/d28f4bb02c67527a2abf26c024dbf89541d4bf4f
* Tweak: Improve webkit hold effect. https://github.com/eepiemi/Materialbook/commit/f5f843822813ef034f9283a18b60d58f41b0772a
* Fix: Forced app refresh after changing screen orientation. (#10) https://github.com/eepiemi/Materialbook/commit/d534adabada18b3adbc8814be3288043c2d78e09
* Fix: Rewrite the link sanitizer. (#13, #16, #20, #28, #42, #63) https://github.com/eepiemi/Materialbook/commit/c40b58407c4cffdc9373e083e63d5d1869cd3402
* l10n: Update and complete Arabic translation. Thanks, @mouadbt! (#12) https://github.com/eepiemi/Materialbook/commit/b6d3ad6472cd1b5efda4ead45b1ae8f379203d4a
* l10n: Update Bengali translation. Thanks, @sam-reza! https://github.com/eepiemi/Materialbook/commit/ffcd012dedd8de454aa8ed81eec4d655436197a4
* l10n: Add Italian translation. Thanks, @deviato! (#39) https://github.com/eepiemi/Materialbook/commit/f9a2a596bf6e2f9a8520d2a5a212331fa02552c6
* l10n: Update Bengali translation. Thanks, @smbd-az! https://github.com/eepiemi/Materialbook/commit/c2e42aec28aa49ba4da89f875ed0d1956376f658
* l10n: Add Polish translation. Thanks, @freedevgraph! https://github.com/eepiemi/Materialbook/commit/de851154b64a845ef8130c403eb5a98d12866253
* l10n: Update Chinese (Traditional Han script) translation. Thanks, @freedevgraph! https://github.com/eepiemi/Materialbook/commit/524de137546d7d8ff0efa27861ebe9e27eb84b60
* l10n: Add Indonesian translation. Thanks, Steven Felix! https://github.com/eepiemi/Materialbook/commit/b04f7f779fba9c05ccbcaaacf1aa4c071c6ed3c5
* l10n: Update Indonesian translation. Thanks, Steven Felix! https://github.com/eepiemi/Materialbook/commit/1759705b6cff53a462b7673637dec366e020c283
* l10n: Update Polish translation. Thanks, @Alangator5158! https://github.com/eepiemi/Materialbook/commit/2ea3916577cca6986037659d48a8914200ebca02
* l10n: Fill in translation gaps. Assisted by machine translation. https://github.com/eepiemi/Materialbook/commit/8387b8488bd0da52e42d991681382256d7a0eb4d
* Chore: Bump dependencies, Gradle and compileSdk. https://github.com/eepiemi/Materialbook/commit/a874787680a3838e7cb8143f4600cdcbb8f6ff0c
* Chore: Update create-release.yml. https://github.com/eepiemi/Materialbook/commit/7e3cf1b28cbdaa785800ce95a84338606901c4da
* Chore: Update .gitignore. https://github.com/eepiemi/Materialbook/commit/533c2d43bac3ed01c228ccd7778ef7728e45187c
* Repo: Materialbook is now on Weblate! 
* Repo: Add language breakdown widget. https://github.com/eepiemi/Materialbook/commit/bbdd6ebf95850ce0caa60a2893c46eb69d4920a1
* Repo: Add contributors widget. https://github.com/eepiemi/Materialbook/commit/227a618dd0efc917e3e43631511b291f8a5506f0

### Already in v1.0.0 via remote scripts:
* Fix: Reels hiding. https://github.com/eepiemi/Materialbook/commit/f6574d42d4cbb7f12d920d9688835388a4f4cf35 https://github.com/eepiemi/Materialbook/commit/a7f8f5eff3fd017f07212fbae8b7b0abe6ba0eef
* Fix: Adblock in mobile layout. (#29) https://github.com/eepiemi/Materialbook/commit/d18f970fa4a093b9ad30d1a7ff1c1d291c4e65e0

> [!NOTE]
> I'm sorry for the wait again. Next updates with be smaller.

> [!TIP]
> You can now help get everything translated via Weblate [here!](https://hosted.weblate.org/engage/materialbook)
> Any help with weird translations and whatnot will be highly appreciated!!