package ascii_art;

/**
 * ImageLoadException class
 *
 * This custom exception is used to handle errors related to image loading
 * within the Shell application.
 *
 * It extends the Exception class, allowing for customized error messages when
 * an image fails to load.
 */

public class ImageLoadException extends Exception{

    /**
     * Constructs a new ImageLoadException with the specified error message.
     *
     * @param messageException The error message associated with this exception.
     */
    public ImageLoadException(String messageException){
        super(messageException);

    }
}
