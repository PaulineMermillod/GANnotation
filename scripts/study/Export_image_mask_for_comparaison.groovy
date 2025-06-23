pixelSize = 1.2

def entry        = getProjectEntry()
def server       = getCurrentServer()
def imageData    = getCurrentImageData()
def model_name    = null
def channel_name  = null


if (entry.containsMetadata("model")) {
    model_name = entry.getMetadataValue("model")
}else {
    model_name = "GT"
}

if (entry.containsMetadata("channel")) {
    channel_name = entry.getMetadataValue("channel")
}else {
    channel_name = "GT"
}


// make a directory
def dir = Projects.getBaseDirectory( getProject() )
def save_dir = new File (dir , "myOutputLabel_git")
save_dir.mkdir()

annots = getAnnotationObjects()
if (annots == null ) {
    print "No annotation found in the current image"
    return
}

annots.each { if (it.getROI().toString().split(" ")[0] == "Rectangle") it.setPathClass( getPathClass ("Export Square") ) }

if (Double.isFinite(pixelSize) && pixelSize > 0) {
    downsample = pixelSize / server.getPixelCalibration().getAveragedPixelSize().doubleValue();
} else {
    downsample = 1.0;
}
     
def request   = RegionRequest.createInstance( server , downsample)
def imageName = GeneralTools.stripExtension(imageData.getServer().getMetadata().getName());

File maskFile = new File(save_dir, imageName + "_model_" + model_name + "_channel_" + channel_name +"_" + pixelSize +"_masks.tif");


// save annotations (some QuPath objects (sort of ROI) hand-made) 
// as label image (a.k.a "count mask", pixel value = object index)

// getAnnotations and transform them to label image

LabeledImageServer labelServer = new LabeledImageServer.Builder(imageData)
                                                        .backgroundLabel(0, ColorTools.BLACK)
                                                        .multichannelOutput(false)
                                                        .useInstanceLabels()
                                                        .useFilter(o -> o.getPathClass() == null) // Keep only objects with no PathClass
                                                        .build();


ImageWriterTools.writeImageRegion(labelServer, request, maskFile.getAbsolutePath());
logger.info("Saved image: \n\t{}", maskFile.getName());

// Save the label image in the directory 

