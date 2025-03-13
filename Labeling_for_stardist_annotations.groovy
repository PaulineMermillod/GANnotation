/**
 * This script provides a general template for cell detection using StarDist in QuPath.
 * This example assumes you have fluorescence image, which has a channel called 'DAPI' 
 * showing nuclei.
 * 
 * If you use this in published work, please remember to cite *both*:
 *  - the original StarDist paper (https://doi.org/10.48550/arXiv.1806.03535)
 *  - the original QuPath paper (https://doi.org/10.1038/s41598-017-17204-5)
 *  
 * There are lots of options to customize the detection - this script shows some 
 * of the main ones. Check out other scripts and the QuPath docs for more info.
 */
import qupath.lib.gui.scripting.QPEx
import qupath.lib.objects.PathAnnotationObject
import qupath.lib.objects.classes.PathClassFactory
import qupath.lib.roi.RectangleROI

import qupath.ext.stardist.StarDist2D
import qupath.lib.scripting.QP

import groovy.time.TimeCategory

def timeStart = new Date()
//Check annotation
def entry = QP.getProjectEntry()

if (entry.containsMetadata("annotation_method")){
    if ( entry.getMetadataValue("annotation_method")=="stardist" ){
        
        // Define starting pixel
        double start_px_x = 0
        double start_px_y = 0
        
        // Get main data structures
        def imageData = QPEx.getCurrentImageData()
        def server = imageData.getServer()
        def size_px_x = server.getWidth()
        def size_px_y = server.getHeight()
        
        // Create a new Rectangle ROI
        def roi = new RectangleROI(start_px_x, start_px_y, size_px_x, size_px_y)
        
        // Create & new annotation & add it to the object hierarchy
        def annotation = new PathAnnotationObject(roi, PathClassFactory.getPathClass("Region"))
        imageData.getHierarchy().addPathObject(annotation)
        
        def modelPath = "/opt/QuPath/QuPath_Common_Data_0.5/models/dsb2018_heavy_augment.pb"
        
        // Customize how the StarDist detection should be applied
        // Here some reasonable default options are specified
        def stardist = StarDist2D
            .builder(modelPath)
            .createAnnotations()
            .channels('mCherry-H2B')            // Extract channel called 'DAPI'
            .normalizePercentiles(1, 99) // Percentile normalization
            .threshold(0.5)              // Probability (detection) threshold
            .pixelSize(0.9)              // Resolution for detection
        //    .cellExpansion(5)            // Expand nuclei to approximate cell boundaries
            .measureShape()              // Add shape measurements
            .measureIntensity()          // Add cell measurements (in all compartments)
            .build()
        	
        
        stardist.detectObjects(imageData, [annotation])
        stardist.close() // This can help clean up & regain memory
        println('Done!')
        }
        }
def timeStop = new Date()
duration = TimeCategory.minus(timeStop, timeStart)
println duration