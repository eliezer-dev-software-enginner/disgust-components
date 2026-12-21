package disgust.icons;

import megalodonte.components.ResourceIcon;

/**
 * Portable names for drawable icons provided by the Android platform.
 * <p>Each constant points to an {@code android.R.drawable} resource shipped with the system, so
 * the application needs no image of its own. These are legacy platform drawables: their look
 * may vary between Android versions and manufacturers, and some are approximations (for
 * example {@link #BACK} and {@link #FORWARD} use the media previous/next icons).</p>
 */
public enum AndroidIcon implements Icon {
    /** Platform drawable {@code ic_input_add}; announced as "Add". */
    ADD("ic_input_add", "Add"),
    /** Platform drawable {@code ic_dialog_alert}; announced as "Alert". */
    ALERT("ic_dialog_alert", "Alert"),
    /** Platform drawable {@code ic_media_previous} (the media track icon, not a navigation arrow); announced as "Back". */
    BACK("ic_media_previous", "Back"),
    /** Platform drawable {@code ic_menu_camera}; announced as "Camera". */
    CAMERA("ic_menu_camera", "Camera"),
    /** Platform drawable {@code ic_menu_close_clear_cancel}; announced as "Close". */
    CLOSE("ic_menu_close_clear_cancel", "Close"),
    /** Platform drawable {@code ic_menu_delete}; announced as "Delete". */
    DELETE("ic_menu_delete", "Delete"),
    /** Platform drawable {@code ic_menu_edit}; announced as "Edit". */
    EDIT("ic_menu_edit", "Edit"),
    /** Platform drawable {@code ic_media_next} (the media track icon, not a navigation arrow); announced as "Forward". */
    FORWARD("ic_media_next", "Forward"),
    /** Platform drawable {@code ic_menu_gallery}; announced as "Gallery". */
    GALLERY("ic_menu_gallery", "Gallery"),
    /** Platform drawable {@code ic_menu_help}; announced as "Help". */
    HELP("ic_menu_help", "Help"),
    /** Platform drawable {@code ic_dialog_info}; announced as "Information". */
    INFO("ic_dialog_info", "Information"),
    /** Platform drawable {@code ic_menu_manage}; announced as "Manage". */
    MANAGE("ic_menu_manage", "Manage"),
    /** Platform drawable {@code ic_media_pause}; announced as "Pause". */
    PAUSE("ic_media_pause", "Pause"),
    /** Platform drawable {@code ic_media_play}; announced as "Play". */
    PLAY("ic_media_play", "Play"),
    /** Platform drawable {@code ic_menu_save}; announced as "Save". */
    SAVE("ic_menu_save", "Save"),
    /** Platform drawable {@code ic_menu_search}; announced as "Search". */
    SEARCH("ic_menu_search", "Search"),
    /** Platform drawable {@code ic_menu_send}; announced as "Send". */
    SEND("ic_menu_send", "Send"),
    /** Platform drawable {@code ic_menu_share}; announced as "Share". */
    SHARE("ic_menu_share", "Share"),
    /** Platform drawable {@code ic_menu_view}; announced as "View". */
    VIEW("ic_menu_view", "View");

    /** Drawable name inside the {@code android} package, without the {@code drawable/} prefix. */
    private final String resourceName;
    /** English accessibility text announced by screen readers. */
    private final String description;

    /** Binds a constant to its platform drawable.
     * @param resourceName drawable name in {@code android.R.drawable}
     * @param description  accessibility text for the icon
     */
    AndroidIcon(String resourceName, String description) {
        this.resourceName = resourceName;
        this.description = description;
    }

    /** Creates an icon that references the platform drawable as {@code android:drawable/name},
     * which the Android bridge resolves from the system resources instead of the app package.
     * @param size icon width and height, in dp
     * @param tint CSS color applied to the drawable, or {@code null} for the host default
     * @return a new icon component with this constant's description as accessibility text
     */
    @Override public ResourceIcon create(int size, String tint) {
        return new ResourceIcon("android:drawable/" + resourceName, description, size, tint);
    }

    /** Gives the platform drawable name, for code that loads the drawable itself.
     * @return the drawable name in {@code android.R.drawable}, e.g. {@code ic_menu_search}
     */
    public String resourceName() { return resourceName; }
    /** Gives the text that screen readers announce for this icon.
     * @return the English accessibility text of the icon
     */
    public String description() { return description; }
}
