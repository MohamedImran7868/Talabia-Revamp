package src.view;

import javafx.scene.image.Image;

/** The logo of the game: a Sun that is half fire and half ice. */
final class Logo {

    private static final Image IMAGE =
            new Image(Logo.class.getResource("/assets/logo.png").toExternalForm());

    /** Not meant to be created: this class only has static methods. */
    private Logo() {
    }

    /** Returns the picture of the logo. */
    static Image image() {
        return IMAGE;
    }
}
