package ascii_art;
/**
 * ResolutionException class
 *
 * This custom exception is used to handle errors related to image resolution
 * within the ASCII art application.
 *
 * It extends the Exception class, allowing for customized error messages when
 * an invalid or unsupported resolution is encountered, or format.
 */

public class ResolutionException extends Exception{

    /**
     * Constructs a new ResolutionException with a specified detail message.
     * @param resolutionException the detail message explaining the reason for the exception.
     */
    public ResolutionException(String resolutionException){
        super(resolutionException);
    }
}
