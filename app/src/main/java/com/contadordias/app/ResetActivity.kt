package com.contadordias.app

import android.app.Activity
import android.os.Bundle

/** Actividad transparente que solo muestra el diálogo de confirmación (se abre desde el widget). */
class ResetActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Dialogs.confirmReset(this) { finish() }
    }
}
