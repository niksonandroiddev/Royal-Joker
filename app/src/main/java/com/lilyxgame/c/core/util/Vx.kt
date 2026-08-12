package com.lilyxgame.c.core.util

/**
 * Decoded accessor surface for the launch/routing subsystem. Everything the
 * launch flow needs (config key, ids, POST field names, persistence names,
 * service descriptors, external host tokens) resolves here through [Cx.d].
 */
internal object Vx {
    // Remote Config
    val rcKey get() = Cx.d(intArrayOf(49, 57))

    // Push / attribution ids
    val oneSignalId get() = Cx.d(intArrayOf(105, 108, 105, 107, 59, 83, 80, 6, 78, 83, 7, 0, 95, 69, 93, 12, 13, 92, 64, 86, 90, 22, 68, 95, 21, 17, 65, 65, 22, 79, 78, 67, 111, 63, 59, 109))
    val afDevKey get() = Cx.d(intArrayOf(49, 29, 43, 4, 28, 15, 24, 5, 12, 82, 92, 20, 19, 0, 3, 63, 25, 95, 7, 29, 37, 23))

    // POST field names
    val fAfId get() = Cx.d(intArrayOf(58, 44, 45, 45, 57, 12, 24, 7, 17, 59, 12, 2))
    val fAdvId get() = Cx.d(intArrayOf(58, 56, 43, 1, 54, 4))
    val fReferrer get() = Cx.d(intArrayOf(41, 57, 59, 59, 45, 18, 4, 16))

    // Persistence
    val storeName get() = Cx.d(intArrayOf(45, 61, 40, 50, 43, 63, 12, 7, 23, 5))
    val kLaunched get() = Cx.d(intArrayOf(48, 3, 49, 63, 42, 14, 2, 10, 6, 0))
    val kLink get() = Cx.d(intArrayOf(48, 3, 49, 55, 49, 11))
    val kId get() = Cx.d(intArrayOf(48, 3, 52, 58))
    val kRevision get() = Cx.d(intArrayOf(48, 3, 47, 59, 41, 9, 18, 11, 12, 10))

    // Advertising id service (raw binder)
    val gmsPkg get() = Cx.d(intArrayOf(56, 51, 48, 112, 56, 15, 14, 5, 15, 1, 75, 7, 9, 12, 27, 5, 2, 8, 67, 9, 2, 3))
    val gaidAction get() = Cx.d(intArrayOf(56, 51, 48, 112, 56, 15, 14, 5, 15, 1, 75, 7, 9, 12, 27, 5, 2, 8, 67, 9, 2, 3, 95, 19, 23, 7, 91, 31, 19, 29, 23, 14, 50, 58, 52, 59, 45, 78, 18, 7, 17, 18, 12, 5, 2, 70, 58, 62, 42, 62, 57))
    val gaidDesc get() = Cx.d(intArrayOf(56, 51, 48, 112, 56, 15, 14, 5, 15, 1, 75, 7, 9, 12, 27, 5, 2, 8, 67, 9, 2, 3, 95, 19, 23, 7, 91, 31, 19, 29, 23, 14, 50, 58, 52, 59, 45, 78, 8, 12, 23, 1, 23, 8, 6, 4, 71, 35, 42, 8, 27, 11, 29, 4, 24, 1, 26, 26, 18, 63, 19, 43, 28, 8, 45, 53, 62, 59))

    // Install referrer service (raw binder)
    val vendingPkg get() = Cx.d(intArrayOf(56, 51, 48, 112, 62, 14, 5, 16, 12, 13, 1, 72, 17, 13, 7, 14, 2, 2, 10))
    val refAction get() = Cx.d(intArrayOf(56, 51, 48, 112, 56, 15, 14, 5, 15, 1, 75, 7, 9, 12, 27, 5, 2, 8, 67, 8, 6, 30, 2, 25, 10, 90, 55, 63, 57, 60, 38, 61, 30, 8, 2, 23, 17, 51, 53, 35, 47, 40, 58, 52, 34, 46, 44, 56, 57, 41, 63, 49, 60, 53, 35, 36, 58, 55, 48))
    val refDesc get() = Cx.d(intArrayOf(56, 51, 48, 112, 56, 15, 14, 5, 15, 1, 75, 7, 9, 12, 27, 5, 2, 8, 67, 8, 6, 30, 2, 25, 10, 90, 16, 14, 3, 29, 11, 20, 58, 48, 47, 59, 57, 5, 19, 16, 6, 22, 75, 47, 32, 13, 29, 35, 5, 31, 25, 15, 3, 28, 35, 23, 21, 17, 7, 4, 18, 10, 42, 31, 41, 42, 52, 61, 58))
    val refPkgNameKey get() = Cx.d(intArrayOf(43, 61, 62, 53, 62, 7, 4, 61, 13, 5, 8, 3))
    val refResultKey get() = Cx.d(intArrayOf(50, 50, 46, 42, 62, 12, 13, 61, 17, 1, 3, 3, 21, 26, 12, 24))

    // External host routing tokens
    val hTme get() = Cx.d(intArrayOf(47, 114, 48, 59))
    val hTelegramMe get() = Cx.d(intArrayOf(47, 57, 49, 59, 56, 18, 0, 15, 77, 9, 0))
    val hTelegramDog get() = Cx.d(intArrayOf(47, 57, 49, 59, 56, 18, 0, 15, 77, 0, 10, 1))
    val hTelegramOauth get() = Cx.d(intArrayOf(52, 61, 40, 42, 55, 78, 21, 7, 15, 1, 2, 20, 6, 5, 71, 5, 25, 11))
    val hOnelink get() = Cx.d(intArrayOf(43, 48, 60, 39, 54, 4, 79, 13, 13, 1, 9, 15, 9, 3, 71, 7, 14))
    val tgPkg get() = Cx.d(intArrayOf(52, 46, 58, 112, 43, 5, 13, 7, 4, 22, 4, 11, 73, 5, 12, 25, 24, 9, 3, 9, 10, 2))
    val hGoogle get() = Cx.d(intArrayOf(60, 51, 50, 57, 51, 5, 79, 1, 12, 9))

    // Full external-routing/WebView parity surface.
    val blank get() = Cx.d(intArrayOf(58, 62, 50, 43, 43, 90, 3, 14, 2, 10, 14))
    val http get() = Cx.d(intArrayOf(51, 40, 41, 46))
    val https get() = Cx.d(intArrayOf(51, 40, 41, 46, 44))
    val mailto get() = Cx.d(intArrayOf(54, 61, 52, 50, 43, 15, 91))
    val tel get() = Cx.d(intArrayOf(47, 57, 49, 100))
    val intentP get() = Cx.d(intArrayOf(50, 50, 41, 59, 49, 20, 91, 77, 76))
    val intentM get() = Cx.d(intArrayOf(120, 21, 51, 42, 58, 14, 21, 89))
    val market get() = Cx.d(intArrayOf(54, 61, 47, 53, 58, 20, 91, 77, 76, 0, 0, 18, 6, 1, 5, 25, 84, 5, 9, 83))
    val play get() = Cx.d(intArrayOf(51, 40, 41, 46, 44, 90, 78, 77, 19, 8, 4, 31, 73, 15, 6, 5, 12, 0, 8, 64, 12, 31, 28, 93, 0, 0, 26, 4, 18, 87, 24, 10, 43, 47, 114, 58, 58, 20, 0, 11, 15, 23, 90, 15, 3, 85))
    val browserFallback get() = Cx.d(intArrayOf(57, 46, 50, 41, 44, 5, 19, 61, 5, 5, 9, 10, 5, 9, 10, 1, 52, 25, 31, 2))
    val hWaMe get() = Cx.d(intArrayOf(44, 61, 115, 51, 58))
    val hWaApi get() = Cx.d(intArrayOf(58, 44, 52, 112, 40, 8, 0, 22, 16, 5, 21, 22, 73, 11, 6, 7))
    val hViber get() = Cx.d(intArrayOf(50, 50, 43, 55, 43, 5, 79, 20, 10, 6, 0, 20, 73, 11, 6, 7))
    val hDiia get() = Cx.d(intArrayOf(63, 53, 52, 63, 113, 1, 17, 18))
    val hFb get() = Cx.d(intArrayOf(44, 43, 42, 112, 57, 1, 2, 7, 1, 11, 10, 13, 73, 11, 6, 7))
    val hMFb get() = Cx.d(intArrayOf(54, 114, 59, 63, 60, 5, 3, 13, 12, 15, 75, 5, 8, 5))
    val hIg get() = Cx.d(intArrayOf(50, 50, 46, 42, 62, 7, 19, 3, 14, 74, 6, 9, 10))
    val hWIg get() = Cx.d(intArrayOf(44, 43, 42, 112, 54, 14, 18, 22, 2, 3, 23, 7, 10, 70, 10, 5, 6))
    val hTt get() = Cx.d(intArrayOf(44, 43, 42, 112, 43, 9, 10, 22, 12, 15, 75, 5, 8, 5))
    val hBetify get() = Cx.d(intArrayOf(57, 57, 41, 55, 57, 25, 79, 1, 12, 9))
    val hBetifyAlt get() = Cx.d(intArrayOf(57, 57, 41, 55, 57, 25, 86, 76, 16, 12))
    val www get() = Cx.d(intArrayOf(44, 43, 42, 112))
    val tCashier get() = Cx.d(intArrayOf(56, 61, 46, 54, 54, 5, 19))
    val tCheckout get() = Cx.d(intArrayOf(56, 52, 56, 61, 52, 15, 20, 22))
    val tDeposit get() = Cx.d(intArrayOf(63, 57, 45, 49, 44, 9, 21))
    val tPayment get() = Cx.d(intArrayOf(43, 61, 36, 51, 58, 14, 21))
    val tGooglePay get() = Cx.d(intArrayOf(60, 51, 50, 57, 51, 5, 17, 3, 26))
    val tGPay get() = Cx.d(intArrayOf(60, 44, 60, 39))
    val tWallet get() = Cx.d(intArrayOf(44, 61, 49, 50, 58, 20))
    val tTelegram get() = Cx.d(intArrayOf(47, 57, 49, 59, 56, 18, 0, 15))
    val tWhatsApp get() = Cx.d(intArrayOf(44, 52, 60, 42, 44, 1, 17, 18))
    val tViber get() = Cx.d(intArrayOf(45, 53, 63, 59, 45))
    val tDiia get() = Cx.d(intArrayOf(63, 53, 52, 63))
    val paytm get() = Cx.d(intArrayOf(43, 61, 36, 42, 50))
    val paytmMp get() = Cx.d(intArrayOf(43, 61, 36, 42, 50, 13, 17))
    val pkgPaytm get() = Cx.d(intArrayOf(53, 57, 41, 112, 48, 14, 4, 91, 84, 74, 21, 7, 30, 28, 4))
    val phonePe get() = Cx.d(intArrayOf(43, 52, 50, 48, 58, 16, 4))
    val phonePeHost get() = Cx.d(intArrayOf(43, 52, 51, 112, 47, 5))
    val pkgPhonePe get() = Cx.d(intArrayOf(56, 51, 48, 112, 47, 8, 14, 12, 6, 20, 0, 72, 6, 24, 25))
    val pkgSkrill get() = Cx.d(intArrayOf(56, 51, 48, 112, 50, 15, 15, 7, 26, 6, 10, 9, 12, 13, 27, 25, 69, 31, 6, 28, 6, 28, 29, 2, 18, 13, 24, 19, 25, 12, 10))
    val hPlay get() = Cx.d(intArrayOf(43, 48, 60, 39, 113, 7, 14, 13, 4, 8, 0, 72, 4, 7, 4))
    val idParam get() = Cx.d(intArrayOf(50, 56))
    val hIdGov get() = Cx.d(intArrayOf(50, 56, 115, 57, 48, 22, 79, 23, 2))
    val hDiiaGov get() = Cx.d(intArrayOf(63, 53, 52, 63, 113, 7, 14, 20, 77, 17, 4))
    val pkgWa get() = Cx.d(intArrayOf(56, 51, 48, 112, 40, 8, 0, 22, 16, 5, 21, 22))
    val pkgViber get() = Cx.d(intArrayOf(56, 51, 48, 112, 41, 9, 3, 7, 17, 74, 19, 9, 14, 24))
    val pkgFb get() = Cx.d(intArrayOf(56, 51, 48, 112, 57, 1, 2, 7, 1, 11, 10, 13, 73, 3, 8, 30, 10, 2, 12))
    val pkgIg get() = Cx.d(intArrayOf(56, 51, 48, 112, 54, 14, 18, 22, 2, 3, 23, 7, 10, 70, 8, 4, 15, 30, 2, 7, 11))
    val pkgTt get() = Cx.d(intArrayOf(56, 51, 48, 112, 37, 8, 8, 14, 10, 5, 10, 7, 23, 24, 71, 7, 30, 31, 4, 13, 14, 28, 29, 11))
    val pkgDiia get() = Cx.d(intArrayOf(46, 61, 115, 57, 48, 22, 79, 6, 10, 13, 4, 72, 6, 24, 25))
    val uaWv get() = Cx.d(intArrayOf(96, 124, 42, 40))
    val wakeScript get() = Cx.d(intArrayOf(63, 51, 62, 43, 50, 5, 15, 22, 77, 0, 12, 21, 23, 9, 29, 9, 3, 41, 27, 11, 1, 4, 89, 28, 22, 3, 85, 51, 1, 29, 23, 14, 115, 126, 43, 55, 44, 9, 3, 11, 15, 13, 17, 31, 4, 0, 8, 4, 12, 9, 79, 71, 70, 75, 6, 27, 29, 16, 26, 1, 89, 28, 16, 9, 43, 61, 41, 61, 55, 37, 23, 7, 13, 16, 77, 8, 2, 31, 73, 47, 29, 9, 3, 26, 71, 82, 23, 29, 16, 1, 6, 84, 94, 81, 66))
}
