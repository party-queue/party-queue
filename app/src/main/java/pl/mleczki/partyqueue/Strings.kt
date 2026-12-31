package pl.mleczki.partyqueue

import android.content.Context
import androidx.annotation.StringRes

/**
 * A user-facing error that carries its [R.string] key instead of finished text, so each surface can show it in its
 * own language: the host UI resolves it with the phone's locale, the guest API with the guest browser's language.
 * The plain-message form stays for internal errors that are never localized.
 */
class PartyException(
    @StringRes val resId: Int = 0,
    vararg val args: Any,
    message: String? = null,
) : Exception(message ?: if (resId != 0) "error#$resId" else null) {
    constructor(message: String) : this(0, message = message)
}

/** The host app's language (per-app language setting or the system one). */
fun PartyException.resolve(context: Context): String =
    if (resId != 0) context.getString(resId, *args)
    else message ?: context.getString(R.string.error_generic)

/** What to show the host for any failure: the localized text for our own errors, the raw message otherwise. */
fun userMessage(context: Context, e: Throwable): String = when (e) {
    is PartyException -> e.resolve(context)
    else -> e.message?.takeIf { it.isNotBlank() } ?: context.getString(R.string.error_generic)
}
