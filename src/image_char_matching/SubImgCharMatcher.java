package image_char_matching;

import ascii_art.InvalidFormatException;

import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * SubImgCharMatcher is responsible for mapping grayscale brightness values to ASCII characters
 * based on their visual brightness when rendered as 16x16 boolean arrays.
 * It supports various rounding modes (up, down, nearest) and dynamic character sets.
 */
public class SubImgCharMatcher {
    private static final double MAX_COLOR_RANGE=256.0;
    private static final int BOOLEAN_ARRAY_SIZE=16;
    private static final String ERROR_EMPTY_MAP="No characters in normalized map.";
    private final TreeMap<Double, TreeSet<Character>> brightnessMap;
    private final TreeMap<Double, TreeSet<Character>> normalizedMap;

    /**
     * Constructs the matcher with an initial charset.
     * Computes brightness for each character and normalizes the map.
     * @param charset The initial set of characters to use for matching.
     */
    public SubImgCharMatcher(char[] charset){
        brightnessMap = new TreeMap<>();
        normalizedMap = new TreeMap<>();
        for (char c : charset) {
            addChar(c);
        }
        updateNormalized();
    }
    /**
     * Returns the closest matching character for a given normalized brightness using absolute rounding.
     * @param brightness A normalized brightness value in the range [0,1]
     * @return Closest matching character
     */
    public char getCharByImageBrightness(double brightness) {
        Map.Entry<Double, TreeSet<Character>> floor = normalizedMap.floorEntry(brightness);
        Map.Entry<Double, TreeSet<Character>> ceiling = normalizedMap.ceilingEntry(brightness);
        if (floor == null){
            return ceiling.getValue().first();
        }
        if (ceiling == null){
            return floor.getValue().first();
        }

        double distFloor = Math.abs(brightness - floor.getKey());
        double distCeil = Math.abs(brightness - ceiling.getKey());

        if (distFloor <= distCeil){
            return floor.getValue().first();
        }
        else{
            return ceiling.getValue().first();
        }
    }
    /**
     * Returns a set of all characters currently available for matching.
     * @return A TreeSet of characters
     */
    public TreeSet<Character> getAllChars() {
        TreeSet<Character> allChars = new TreeSet<>();
        for (TreeSet<Character> set : brightnessMap.values()) {
            allChars.addAll(set);
        }
        return allChars;
    }
    /**
     * Removes a character from the matcher and triggers normalization update if needed.
     * @param c Character to remove
     */
    public void removeChar(char c) {
        Double brightness = RemoveFromBrightnessMap(c);
        if (brightness == null) return;

        removeFromNormalizedMap(c);
        normalizeForRemoval();
    }
    /**
     * Removes a character from the brightnessMap and returns the brightness it was mapped to.
     * @param c Character to remove
     * @return The brightness key, or null if not found
     */
    private Double RemoveFromBrightnessMap(char c) {
        for (Map.Entry<Double, TreeSet<Character>> entry : brightnessMap.entrySet()) {
            TreeSet<Character> set = entry.getValue();
            if (set.remove(c)) {
                if (set.isEmpty()) {
                    brightnessMap.remove(entry.getKey());
                }
                return entry.getKey();
            }
        }
        return null;
    }
    /**
     * Removes a character from the normalizedMap.
     * @param c Character to remove
     */
    private void removeFromNormalizedMap(char c) {
        for (Map.Entry<Double, TreeSet<Character>> entry : normalizedMap.entrySet()) {
            TreeSet<Character> set = entry.getValue();
            if (set.remove(c)) {
                if (set.isEmpty()) {
                    normalizedMap.remove(entry.getKey());
                }
                break;
            }
        }
    }
    /**
     * Checks if normalization range changed after removal, and updates if needed.
     */
    private void normalizeForRemoval() {
        if (brightnessMap.isEmpty()) {
            normalizedMap.clear();
            return;
        }
        updateNormalized();
    }
    /**
     * Regenerates the normalizedMap from the current brightnessMap.
     * Clears old mappings and recomputes from updated brightness range.
     */
    private void updateNormalized(){
        normalizedMap.clear();
        if (brightnessMap.isEmpty()) return;
        double min = brightnessMap.firstKey();
        double max = brightnessMap.lastKey();
        for (Map.Entry<Double, TreeSet<Character>> entry : brightnessMap.entrySet()){

            double normalized = normalizedChar(entry.getKey(), min, max);
            normalizedMap.computeIfAbsent(normalized, k -> new TreeSet<>()).addAll(entry.getValue());
        }
    }
    /**
     * Normalizes a brightness value to the [0,1] range.
     * @param value Raw brightness
     * @param minVal Minimum brightness in map
     * @param maxVal Maximum brightness in map
     * @return Normalized brightness in [0,1]
     */
    private double normalizedChar(double value, double minVal, double maxVal){
        return (value-minVal)/(maxVal-minVal);
    }
    /**
     * Adds a new character to the matcher by computing its brightness and inserting it.
     * Automatically triggers normalization update.
     * @param c Character to add
     */
    public void addChar(char c) {
        double brightness = computeCharBrightness(c);
        brightnessMap.computeIfAbsent(brightness, k -> new TreeSet<>()).add(c);
        updateNormalized();
    }
    private double computeCharBrightness(char c) {
        boolean[][] boolArray = CharConverter.convertToBoolArray(c);
        int count = 0;
        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < BOOLEAN_ARRAY_SIZE; j++) {
                if (boolArray[i][j]) {
                    count++;
                }
            }
        }
        return count / MAX_COLOR_RANGE;
    }

    /**
     * Retrieves the closest higher-brightness character.
     *
     * @param brightness Target brightness value.
     * @return The closest higher-brightness character.
     */

    public char getCharUp(double brightness){
        Map.Entry<Double, TreeSet<Character>> ceiling = normalizedMap.ceilingEntry(brightness);
        if (ceiling!=null){
            return ceiling.getValue().first();
        }else{
            //THERE IS NO CHAR WITH BIGGER BRIGHTNESS SO RETURN THE BRIGHTNESS ONE
            return normalizedMap.lastEntry().getValue().first();
        }

    }

    /**
     * Retrieves the closest lower-brightness character.
     *
     * @param brightness Target brightness value.
     * @return The closest lower-brightness character.
     */
    public char getCharDown(double brightness){
        Map.Entry<Double, TreeSet<Character>> floor = normalizedMap.floorEntry(brightness);
        if (floor!=null){
            return floor.getValue().first();
        }else{
            //THERE IS NO CHAR WITH BIGGER BRIGHTNESS SO RETURN THE BRIGHTNESS ONE
            return normalizedMap.firstEntry().getValue().first();
        }
    }
}
