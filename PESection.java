// src/main/java/com/malware/core/PESection.java
package core;

public record PESection(
        String name,
        long virtualAddress,
        long virtualSize,
        long rawOffset,
        long rawSize,
        double entropy
) {
    public boolean isHighEntropy() {
        return entropy >= 7.0; // Standard threshold for packed/encrypted code
    }
}