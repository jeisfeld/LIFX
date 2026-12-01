# FragmentManager records concrete fragment names in saved Android state.
-keep class de.jeisfeld.lifx.app.** extends androidx.fragment.app.Fragment {
    public <init>();
}

# Bundle and Intent arguments use Java serialization for devices and color data.
# Preserve their class names, serializable fields, and explicit version IDs.
-keep class de.jeisfeld.lifx.lan.** implements java.io.Serializable {
    static final long serialVersionUID;
    !static !transient <fields>;
}

# Some color payloads are anonymous subclasses instantiated in the Android app.
-keep class de.jeisfeld.lifx.app.** extends de.jeisfeld.lifx.lan.type.MultizoneColors {
    static final long serialVersionUID;
    !static !transient <fields>;
}
-keep class de.jeisfeld.lifx.app.** extends de.jeisfeld.lifx.lan.type.TileColors {
    static final long serialVersionUID;
    !static !transient <fields>;
}
-keep class de.jeisfeld.lifx.app.** extends de.jeisfeld.lifx.lan.type.TileChainColors {
    static final long serialVersionUID;
    !static !transient <fields>;
}

# These enums cross the same boundary directly or as fields of a payload.
-keep enum de.jeisfeld.lifx.app.animation.AnimationData$AnimationType { *; }
-keep enum de.jeisfeld.lifx.app.storedcolors.StoredColorsDialogFragment$StoreColorType { *; }
-keep enum de.jeisfeld.lifx.app.storedcolors.StoredColorsViewAdapter$MultizoneOrientation { *; }
-keep enum de.jeisfeld.lifx.lan.animation.MultizoneMoveDefinition$Direction { *; }
-keep enum de.jeisfeld.lifx.lan.animation.TileChainWaveDefinition$Direction { *; }
-keep enum de.jeisfeld.lifx.lan.animation.TileChainWaveDefinition$Form { *; }
-keep enum de.jeisfeld.lifx.lan.type.Product { *; }
-keep enum de.jeisfeld.lifx.lan.type.TileInfo$Rotation { *; }
-keep enum de.jeisfeld.lifx.lan.type.Vendor { *; }
