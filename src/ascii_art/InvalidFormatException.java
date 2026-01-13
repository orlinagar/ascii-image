package ascii_art;
/**
 * InvalidFormatException class
 *
 * This custom exception is used to handle errors related to invalid format command or variable
 * within the ASCII art application.
 *
 * It extends the Exception class, allowing for customized error messages when
 * an invalid format is encountered.
 */

public class InvalidFormatException extends Exception{
    /**
     * Constructs a new InvalidFormatException with the specified error message.
     *
     * @param InvalidCommandException The error message associated with this exception.
     */

    public InvalidFormatException(String InvalidCommandException){
        super(InvalidCommandException);
    }

}

