package com.automation.utils;

import com.automation.base.BaseTest;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.comparison.ImageDiff;
import ru.yandex.qatools.ashot.comparison.ImageDiffer;
import ru.yandex.qatools.ashot.coordinates.WebDriverCoordsProvider;
import ru.yandex.qatools.ashot.cropper.indent.BlurFilter;
import ru.yandex.qatools.ashot.cropper.indent.IndentCropper;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;

/**
 * VisualTestUtils class provides utility methods for visual testing using Ashot library.
 * This class handles screenshot capture, comparison with baseline images, and diff generation.
 * 
 * Features:
 * - Full page screenshot comparison
 * - Element-specific screenshot comparison  
 * - Screenshot comparison with ignored elements
 * - Automatic baseline creation if not exists
 * - Diff image generation highlighting changes
 * - Integration with ExtentReports for visual evidence
 * 
 * @author Automation Framework Team
 * @version 1.0
 */
public class VisualTestUtils {
    
    private static final Logger logger = LogManager.getLogger(VisualTestUtils.class);
    
    // Directory paths
    private static final String BASELINES_DIR = System.getProperty("user.dir") + "/src/test/resources/visual-baselines/";
    private static final String ACTUAL_DIR = System.getProperty("user.dir") + "/reports/visual-actual/";
    private static final String DIFF_DIR = System.getProperty("user.dir") + "/reports/visual-diff/";
    
    // Relative paths from reports directory for HTML report
    private static final String RELATIVE_BASELINES_DIR = "../src/test/resources/visual-baselines/";
    private static final String RELATIVE_ACTUAL_DIR = "./visual-actual/";
    private static final String RELATIVE_DIFF_DIR = "./visual-diff/";
    
    // Image comparison threshold (0.0 = exact match, 1.0 = completely different)
    private static final double COMPARISON_THRESHOLD = 0.001; // Reduced threshold for more precise comparison
    
    // Ensure directories exist
    static {
        createDirectoryIfNotExists(BASELINES_DIR);
        createDirectoryIfNotExists(ACTUAL_DIR);
        createDirectoryIfNotExists(DIFF_DIR);
    }
    
    /**
     * Take a full page screenshot and compare with baseline image
     * 
     * @param driver WebDriver instance
     * @param baselineImageName Name of the baseline image (without extension)
     * @return true if images match or baseline was created, false if there are differences
     */
    public static boolean takeAndCompareSnapshot(WebDriver driver, String baselineImageName) {
        logger.info("Starting full page visual comparison for: " + baselineImageName);
        
        try {
            // Take screenshot using AShot
            Screenshot screenshot = new AShot()
                    .shootingStrategy(ShootingStrategies.viewportPasting(1000))
                    .takeScreenshot(driver);
            
            BufferedImage actualImage = screenshot.getImage();
            
            // Save actual image
            String actualImagePath = ACTUAL_DIR + baselineImageName + "_actual.png";
            saveImage(actualImage, actualImagePath);
            
            // Check if baseline exists
            String baselineImagePath = BASELINES_DIR + baselineImageName + ".png";
            File baselineFile = new File(baselineImagePath);
            
            if (!baselineFile.exists()) {
                // Create baseline image
                saveImage(actualImage, baselineImagePath);
                logger.info("Baseline image created: " + baselineImagePath);
                BaseTest.getExtentTest().pass("Baseline image created for: " + baselineImageName);
                // FIX: Use relative path for HTML report
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_BASELINES_DIR + baselineImageName + ".png");
                return true;
            }
            
            // Load baseline image and compare
            BufferedImage baselineImage = ImageIO.read(baselineFile);
            return compareImagesAndGenerateReport(actualImage, baselineImage, baselineImageName, "Full Page");
            
        } catch (Exception e) {
            logger.error("Error during full page visual comparison for: " + baselineImageName, e);
            BaseTest.getExtentTest().fail("Visual comparison failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Take screenshot of a specific WebElement and compare with baseline
     * 
     * @param driver WebDriver instance
     * @param element WebElement to capture
     * @param baselineImageName Name of the baseline image (without extension)
     * @return true if images match or baseline was created, false if there are differences
     */
    public static boolean takeAndCompareElementSnapshot(WebDriver driver, WebElement element, String baselineImageName) {
        logger.info("Starting element visual comparison for: " + baselineImageName);
        
        try {
            // Take screenshot of specific element using AShot
            Screenshot screenshot = new AShot()
                    .coordsProvider(new WebDriverCoordsProvider())
                    .takeScreenshot(driver, element);
            
            BufferedImage actualImage = screenshot.getImage();
            
            // Save actual image
            String actualImagePath = ACTUAL_DIR + baselineImageName + "_actual.png";
            saveImage(actualImage, actualImagePath);
            
            // Check if baseline exists
            String baselineImagePath = BASELINES_DIR + baselineImageName + ".png";
            File baselineFile = new File(baselineImagePath);
            
            if (!baselineFile.exists()) {
                // Create baseline image
                saveImage(actualImage, baselineImagePath);
                logger.info("Baseline image created: " + baselineImagePath);
                BaseTest.getExtentTest().pass("Baseline image created for element: " + baselineImageName);
                // FIX: Use relative path for HTML report
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_BASELINES_DIR + baselineImageName + ".png");
                return true;
            }
            
            // Load baseline image and compare
            BufferedImage baselineImage = ImageIO.read(baselineFile);
            return compareImagesAndGenerateReport(actualImage, baselineImage, baselineImageName, "Element");
            
        } catch (Exception e) {
            logger.error("Error during element visual comparison for: " + baselineImageName, e);
            BaseTest.getExtentTest().fail("Element visual comparison failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Take full page screenshot while ignoring specified elements
     * 
     * @param driver WebDriver instance
     * @param baselineImageName Name of the baseline image (without extension)
     * @param elementsToIgnore Set of By locators for elements to ignore during comparison
     * @return true if images match or baseline was created, false if there are differences
     */
    public static boolean takeAndCompareSnapshotWithIgnoredElements(WebDriver driver, String baselineImageName, Set<By> elementsToIgnore) {
        logger.info("Starting full page visual comparison with ignored elements for: " + baselineImageName);
        
        try {
            AShot aShot = new AShot()
                    .shootingStrategy(ShootingStrategies.viewportPasting(1000));
            
            // Add ignored elements if provided
            if (elementsToIgnore != null && !elementsToIgnore.isEmpty()) {
                for (By elementLocator : elementsToIgnore) {
                    try {
                        WebElement elementToIgnore = driver.findElement(elementLocator);
                        aShot = aShot.addIgnoredElement(elementLocator);
                        logger.info("Added ignored element: " + elementLocator.toString());
                    } catch (Exception e) {
                        logger.warn("Could not find element to ignore: " + elementLocator.toString());
                    }
                }
            }
            
            Screenshot screenshot = aShot.takeScreenshot(driver);
            BufferedImage actualImage = screenshot.getImage();
            
            // Save actual image
            String actualImagePath = ACTUAL_DIR + baselineImageName + "_actual.png";
            saveImage(actualImage, actualImagePath);
            
            // Check if baseline exists
            String baselineImagePath = BASELINES_DIR + baselineImageName + ".png";
            File baselineFile = new File(baselineImagePath);
            
            if (!baselineFile.exists()) {
                // Create baseline image
                saveImage(actualImage, baselineImagePath);
                logger.info("Baseline image created with ignored elements: " + baselineImagePath);
                BaseTest.getExtentTest().pass("Baseline image created with ignored elements: " + baselineImageName);
                // FIX: Use relative path for HTML report
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_BASELINES_DIR + baselineImageName + ".png");
                return true;
            }
            
            // Load baseline image and compare
            BufferedImage baselineImage = ImageIO.read(baselineFile);
            return compareImagesAndGenerateReport(actualImage, baselineImage, baselineImageName, "Full Page with Ignored Elements");
            
        } catch (Exception e) {
            logger.error("Error during visual comparison with ignored elements for: " + baselineImageName, e);
            BaseTest.getExtentTest().fail("Visual comparison with ignored elements failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Compare two BufferedImage objects and generate diff report
     * 
     * @param actualImage Actual screenshot image
     * @param baselineImage Baseline image to compare against
     * @param baselineImageName Name of the baseline image
     * @param comparisonType Type of comparison (Full Page, Element, etc.)
     * @return true if images match within threshold, false otherwise
     */
    private static boolean compareImagesAndGenerateReport(BufferedImage actualImage, BufferedImage baselineImage, 
                                                        String baselineImageName, String comparisonType) {
        try {
            // Perform image comparison using ImageDiffer
            ImageDiffer imageDiffer = new ImageDiffer();
            ImageDiff diff = imageDiffer.makeDiff(baselineImage, actualImage);
            
            boolean hasDifferences = diff.hasDiff();
            double diffPercentage = calculateDiffPercentage(diff);
            
            logger.info("Visual comparison completed for: " + baselineImageName + 
                       " | Has Differences: " + hasDifferences + 
                       " | Diff Percentage: " + String.format("%.3f%%", diffPercentage));
            
            if (hasDifferences && diffPercentage > COMPARISON_THRESHOLD) {
                // Save diff image highlighting differences
                String diffImageName = baselineImageName + "_diff_" + getCurrentTimestamp() + ".png";
                String diffImagePath = DIFF_DIR + diffImageName;
                BufferedImage diffImage = diff.getMarkedImage();
                saveImage(diffImage, diffImagePath);
                
                // Log failure with detailed information
                String failureMessage = String.format(
                    "%s Visual Comparison FAILED for '%s'. Diff Percentage: %.3f%% (Threshold: %.3f%%)",
                    comparisonType, baselineImageName, diffPercentage, COMPARISON_THRESHOLD
                );
                
                logger.error(failureMessage);
                BaseTest.getExtentTest().fail(failureMessage);
                // FIX: Use relative paths for all images
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_DIFF_DIR + diffImageName, "🔍 Diff Image - Changes Highlighted in Red");
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_ACTUAL_DIR + baselineImageName + "_actual.png", "📸 Actual Screenshot");
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_BASELINES_DIR + baselineImageName + ".png", "✅ Baseline Image");
                
                return false;
            } else {
                // Images match within acceptable threshold
                String successMessage = String.format(
                    "%s Visual Comparison PASSED for '%s'. Diff Percentage: %.3f%% (Within Threshold: %.3f%%)",
                    comparisonType, baselineImageName, diffPercentage, COMPARISON_THRESHOLD
                );
                
                logger.info(successMessage);
                BaseTest.getExtentTest().pass(successMessage);
                // FIX: Use relative path for actual image
                BaseTest.getExtentTest().addScreenCaptureFromPath(RELATIVE_ACTUAL_DIR + baselineImageName + "_actual.png", "✅ Actual Image (Matched)");
                
                return true;
            }
            
        } catch (Exception e) {
            logger.error("Error during image comparison for: " + baselineImageName, e);
            BaseTest.getExtentTest().fail("Image comparison failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Calculate difference percentage between images
     * 
     * @param diff ImageDiff object containing comparison results
     * @return Difference percentage as double
     */
    private static double calculateDiffPercentage(ImageDiff diff) {
        if (!diff.hasDiff()) {
            return 0.0;
        }
        
        try {
            // Calculate diff percentage based on different pixels
            int totalPixels = diff.getMarkedImage().getWidth() * diff.getMarkedImage().getHeight();
            int differentPixels = diff.getDiffSize();
            return ((double) differentPixels / totalPixels) * 100;
        } catch (Exception e) {
            logger.warn("Could not calculate exact diff percentage, using default comparison", e);
            return diff.hasDiff() ? 100.0 : 0.0;
        }
    }
    
    /**
     * Save BufferedImage to specified path
     * 
     * @param image BufferedImage to save
     * @param imagePath Full path where image should be saved
     * @throws IOException if file cannot be written
     */
    private static void saveImage(BufferedImage image, String imagePath) throws IOException {
        File imageFile = new File(imagePath);
        
        // Create parent directories if they don't exist
        if (imageFile.getParentFile() != null) {
            imageFile.getParentFile().mkdirs();
        }
        
        ImageIO.write(image, "PNG", imageFile);
        logger.debug("Image saved: " + imagePath);
    }
    
    /**
     * Create directory if it doesn't exist
     * 
     * @param directoryPath Path of the directory to create
     */
    private static void createDirectoryIfNotExists(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (created) {
                logger.info("Directory created: " + directoryPath);
            } else {
                logger.warn("Could not create directory: " + directoryPath);
            }
        }
    }
    
    /**
     * Get current timestamp as string for file naming
     * 
     * @return Formatted timestamp string
     */
    private static String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
    }
    
    /**
     * Clean up old test artifacts (actual and diff images) older than specified days
     * 
     * @param daysToKeep Number of days to keep files (default: 7)
     */
    public static void cleanupOldTestArtifacts(int daysToKeep) {
        logger.info("Cleaning up old test artifacts older than " + daysToKeep + " days");
        
        try {
            cleanupDirectory(ACTUAL_DIR, daysToKeep);
            cleanupDirectory(DIFF_DIR, daysToKeep);
            logger.info("Old test artifacts cleanup completed");
        } catch (Exception e) {
            logger.error("Error during cleanup of old test artifacts", e);
        }
    }
    
    /**
     * Clean up files in specified directory older than given days
     * 
     * @param directoryPath Path of directory to clean
     * @param daysToKeep Number of days to keep files
     */
    private static void cleanupDirectory(String directoryPath, int daysToKeep) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return;
        }
        
        long cutoffTime = System.currentTimeMillis() - (daysToKeep * 24L * 60L * 60L * 1000L);
        
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.lastModified() < cutoffTime) {
                    if (file.delete()) {
                        logger.debug("Deleted old file: " + file.getName());
                    }
                }
            }
        }
    }
    
    /**
     * Get baseline images directory path
     * 
     * @return Baseline directory path
     */
    public static String getBaselineDirectory() {
        return BASELINES_DIR;
    }
    
    /**
     * Get actual images directory path
     * 
     * @return Actual images directory path
     */
    public static String getActualDirectory() {
        return ACTUAL_DIR;
    }
    
    /**
     * Get diff images directory path
     * 
     * @return Diff images directory path
     */
    public static String getDiffDirectory() {
        return DIFF_DIR;
    }
    
    /**
     * Set custom comparison threshold for specific test scenarios
     * Note: This is a utility method for advanced scenarios. 
     * The default threshold should work for most cases.
     * 
     * @param threshold Custom threshold (0.0 to 1.0)
     * @deprecated Use default threshold unless specifically needed
     */
    @Deprecated
    public static void setCustomThreshold(double threshold) {
        logger.warn("Using custom comparison threshold: " + threshold + 
                   " (Default: " + COMPARISON_THRESHOLD + ")");
        // Implementation would require refactoring to make COMPARISON_THRESHOLD non-final
        // For now, this serves as a placeholder for future enhancement
    }
}