package com.keitai.launcher;

import android.app.Presentation;
import android.content.Context;
import android.os.Bundle;
import android.view.Display;

/** Puts OuterScreenView on the secondary (outer) display, if Android exposes one. */
final class OuterPresentation extends Presentation {
    OuterPresentation(Context outer, Display display) { super(outer, display); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(new OuterScreenView(getContext()));
    }
}
