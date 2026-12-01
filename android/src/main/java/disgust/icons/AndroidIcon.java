package disgust.icons;

import megalodonte.components.ResourceIcon;

/** Portable names for drawable icons provided by the Android platform. */
public enum AndroidIcon implements Icon {
    ADD("ic_input_add", "Add"),
    ALERT("ic_dialog_alert", "Alert"),
    BACK("ic_media_previous", "Back"),
    CAMERA("ic_menu_camera", "Camera"),
    CLOSE("ic_menu_close_clear_cancel", "Close"),
    DELETE("ic_menu_delete", "Delete"),
    EDIT("ic_menu_edit", "Edit"),
    FORWARD("ic_media_next", "Forward"),
    GALLERY("ic_menu_gallery", "Gallery"),
    HELP("ic_menu_help", "Help"),
    INFO("ic_dialog_info", "Information"),
    MANAGE("ic_menu_manage", "Manage"),
    PAUSE("ic_media_pause", "Pause"),
    PLAY("ic_media_play", "Play"),
    SAVE("ic_menu_save", "Save"),
    SEARCH("ic_menu_search", "Search"),
    SEND("ic_menu_send", "Send"),
    SHARE("ic_menu_share", "Share"),
    VIEW("ic_menu_view", "View");

    private final String resourceName;
    private final String description;

    AndroidIcon(String resourceName, String description) {
        this.resourceName = resourceName;
        this.description = description;
    }

    @Override public ResourceIcon create(int size, String tint) {
        return new ResourceIcon("android:drawable/" + resourceName, description, size, tint);
    }

    public String resourceName() { return resourceName; }
    public String description() { return description; }
}
