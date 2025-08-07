/*
This script will : 
- Connect to your dataset on OMERO
- Open images from the dataset one by one 

/!\ You need to have annotated each images with a full image annotation named with path class :"Training" or " Test"

- for Training images :
	- Resize and downscale if needed 
	- Change the caracteristics (RGB, 8bits, 16bits)
	- Crop in 9 crops while exclude empty crops. Will return a list of valid crops from 0 to 8.
	- Generate corresponding label images and masks for the differents trainings : 
		- X.tif : 			original crop
		- X_masks.tif : 	label image of the original crop
		- X_comb.tif : 		combinaison of the original crop and the mask of ROIs --> for pix2pix training
	- save them all in the folder "1.images_to_sort"
	
- for Test images :
	- resize and downscale if needed
	- Change the caracteristics (RGB, 8bits, 16bits)
	- Crop in 9 crops while exclude empty crops. Will return a list of valid crops from 0 to 8.
	- Generate corresponding label images and masks for the differents trainings : 
		- X.tif : 			original crop
		- X_masks.tif : 	label image of the original crop
	- save them all in the folder "1.test_images" 
	
- Generate artificial masks for Pix2pix (function: KartofelGenerator)

 */
 
// variables : CHANGE THE VARIABLES HERE

crop_size = 256 						//the wanted size of the crop. Must be 128, 256, 512 etc
channel = 5							//the wanted channel of your image. The dataset used is specified in the main readme.md. 2 = High contrast DPC, 3 = Brightfield, 4 = EGFP, 5 = mCherry H2B
//KartoffelGenerator :
n_image = 81							//CHANGE the number of "fake mask" you want. It depends of the wanted ratio real/fake images in your dataset. See readme.md to more infos
image_size = crop_size					//size of the image, must be the same as your training set (crop_size)
nuke_size =	30							//size of nuclei 
nuke_delta = 13							//rotation and shape of nuclei
density_array = [20, 25, 30, 40, 50]	//SET your wanted densities. It can contain as much step as you want (below n_image). Tips : stay in range 10 ~ 50


//Output dir 

def dir = new File(new DirectoryChooser("Choose the output directory").getDirectory())
unsortedDir = new File(dir, "1.images_to_sort")
testDir = new File(dir, "1.test_images")
unsortedDir.mkdirs()
testDir.mkdirs()

//OMERO

#@String(label="Username") USERNAME
#@String(label="Password", style='password', persist=true) PASSWORD
#@String(label="Object to process", choices={"image","dataset","project","well","plate","screen"}) object_type
#@Long(label="Object ID", value=119273) id
#@Boolean(label="Show images", value=false) showImages

#@CommandService cs
#@RoiManager rm


/**
 * Main. Connect to OMERO, process images and disconnect from OMERO
 * 
 */

// Connection to server
host = "omero-server.epfl.ch"
port = 4064
globalIndex = 0
map = new HashMap<>() //key = global index, value = imageId_i

Client user_client = new Client()
user_client.connect(host, port, USERNAME, PASSWORD.toCharArray())



if (user_client.isConnected()){
	println "\nConnected to "+host
	
	try{
		
		switch (object_type){
			case "image":	
				processImage(user_client, user_client.getImage(id), unsortedDir, testDir)
				break	
			case "dataset":
				processDataset(user_client, user_client.getDataset(id), unsortedDir, testDir)
				break
			case "project":
				processProject(user_client, user_client.getProject(id), unsortedDir, testDir)
				break
		}
		println "Importation in FIJI of "+object_type+", id "+id+": DONE !"
		
	} finally{
		user_client.disconnect()
		println "Disonnected from "+host
	}
		
}else{
	println "Not able to connect to "+host
}

println map
println map.size()

/**
 * Display image metadata and import the image in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		image_wpr : OMERO image
 * 
 * */
def processImage(user_client, image_wpr, unsortedDir, testDir){
	def imageName = image_wpr.getName()
	def imp = image_wpr.toImagePlus(user_client)
	IPA(imp, imageName, image_wpr, user_client, map, unsortedDir, testDir, crop_size, channel, n_image, image_size, nuke_size, nuke_delta, density_array)
	
	
}

/**
 * Import all images from a dataset in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		dataset_wpr : OMERO dataset
 * 
 * */
def processDataset( user_client, dataset_wpr, unsortedDir, testDir){
	dataset_wpr.getImages(user_client).each{ img_wpr ->
		processImage(user_client , img_wpr, unsortedDir, testDir)
	}
}


/**
 * Import all images from a dataset in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		dataset_wpr : OMERO dataset
 * */


def processProject( user_client, project_wpr, unsortedDir, testDir){
	project_wpr.getDatasets().each{ dataset_wpr ->
		processDataset(user_client , dataset_wpr, unsortedDir, testDir)
	}
}


def IPA (imp, imageName, image_wpr, user_client, hashmap, unsortedDir, testDir, crop_size, channel, n_image, image_size, nuke_size, nuke_delta, density_array){
	IJ.run("Close All", "")
	imp.show()
	rm.reset()
	ds = (crop_size*3)/imp.getWidth() //compute downscale factor
	X = imp.getWidth() * ds;
	Y = imp.getHeight() * ds;
	W = X / 3;
	H = Y / 3;
	id = image_wpr.getId()
	
	//select channel here
	IJ.run("Make Substack...", "channels=${channel}");
	def img16bit = IJ.getImage();
	IJ.resetMinAndMax(img16bit);
	IJ.run(img16bit, "RGB Color", ""); //pix2pix only support RGB images
	def imgRGB = IJ.getImage();
	
	// load OMERO rois
	println "Loading existing OMERO-ROIs"
	def omeroRois = image_wpr.getROIs(user_client)
	def imageStatus = null
	def filteredOmeroRois = []


	for(ROIWrapper roiWrapper: omeroRois){
		omero.model.Roi omeROI = (omero.model.Roi) roiWrapper.asDataObject().asIObject();
		Shape shape = omeROI.copyShapes().get(0)
		if (shape instanceof Rectangle) {
        def s = new RectangleData(shape)
        def comment = s.getText()
        
        if (comment != null && comment.contains(":")) {
            def pathClass = comment.split(":")[1].trim()
            
            if (pathClass.toLowerCase() == "training") {
                imageStatus = "training"
            } else if (pathClass.toLowerCase() == "test") {
                imageStatus = "test"
            } else {
                println "The annotation has no valid pathClass: $pathClass"
            }
        } else {
            println "Rectangle ROI has no comment or invalid format"
        }
    } else {
        filteredOmeroRois << roiWrapper
    }
	}
	ROIWrapper.toImageJ(filteredOmeroRois).each { rm.addRoi(it) } // convert omero ROIs into ImageJ ROIs
	print imageStatus
	
	//Roi2Labels
	IJ.selectWindow(imgRGB.getTitle())
	cs.run(Rois2Labels.class, true).get()
	def label_image = IJ.getImage();
	IJ.run("Duplicate...", " ");
	def mask_image = IJ.getImage();
	
	//check bit depht to avoid loss of ROI selection
	if (mask_image.getBitDepth()==8) {
		IJ.setRawThreshold(mask_image, 1, 255);
		}else if(mask_image.getBitDepth()==16) {
			IJ.setRawThreshold(mask_image, 1, 65535)
				}
					
	IJ.run(mask_image, "Convert to Mask", "");
	IJ.run(mask_image, "RGB Color", "");
	
	//First pix2pix, then cellpose, because if imageStatus=test, listCrop will be null
	def listCrop = save4pix2pix (imgRGB, mask_image, ds, hashmap, imageStatus, unsortedDir, testDir)
	println listCrop
	save4cellpose (img16bit, label_image, ds, listCrop, imageStatus, unsortedDir, testDir)
}

kartoffelGenerator(n_image=81, image_size=crop_size, nuke_size=30, nuke_delta=13, density_array = [20, 25, 30, 40, 50], savePath="${unsortedDir}/datasets/pix2pix/test")

def save4pix2pix(img, mask_image, ds_factor, hashmap, imageStatus, unsortedDir, testDir){
	
	if (imageStatus == "test") {
		listCrop = null
		
	}else if(imageStatus == "training") {
		
		downscaleImages(img, ds_factor)
		def ds_img = IJ.getImage();
		downscaleImages(mask_image, ds_factor)
		def ds_maskimg = IJ.getImage();
		def listCrop = []//will contain the number of crop per image at each itteration --> to store no-empty crops
	
		for (i = 0; i < 9; i++) {

			X = Math.floor(i % 3) * W;
			Y = Math.floor(i / 3) * H;
		
			// Create a rectangle annotation
			ij.gui.Roi square = new ij.gui.Roi(X, Y, W, H)

			//mask_image
			ds_maskimg.setRoi(square);
			IJ.run(ds_maskimg, "Duplicate...", "title=${globalIndex}_B.tif");
			def imgB = IJ.getImage();
			
			//check if crop contain enough nuclei
			ImageProcessor ip = imgB.getProcessor()
			int[] histogram = ip.getHistogram()
			int blackPixels = histogram[0] // Number of black pixels (value 0)
			double blackPixelsProportion = (double) blackPixels / crop_size**2
			if (blackPixelsProportion > 0.967) {
				continue
			}
			listCrop.add(i)
			globalIndex++
			hashmap.put(globalIndex,"${id}-${i}")
		
			//image
			ds_img.setRoi(square)
			IJ.run(ds_img, "Duplicate...", "title=${id}-${i}_RGB.tif")
			def imgA = IJ.getImage()
	
			//combine
			imgA.show()
			imgB.show()
			IJ.wait(50) // 50 ms = time to make the window activ			
			IJ.run("Combine...", "stack1=[${imgA.getTitle()}] stack2=[${imgB.getTitle()}]");
			def combImg = IJ.getImage();
			dir = new File(unsortedDir, "/datasets/pix2pix/train")
			dir.mkdirs()
			if (imageStatus == "training") {
				IJ.saveAs(combImg, "Tiff", "${unsortedDir}/${id}-${i}_comb.tif");
				combImg.show()
			}
			
			imgA.close()
			imgB.close()
		}
	
	return listCrop
	}
}

def save4cellpose(img, label_img, ds_factor, listCrop = null, unsortedDir, testDir, imageStatus){
	
		if (listCrop == null) {
				dir = new File(unsortedDir, "/datasets/cellpose/test")
				dir.mkdirs()
				IJ.saveAs(img, "Tiff", "${dir}/${id}.tif")
	
				img.close()
						
		}else{
			
			downscaleImages(img, ds_factor)
			def ds_img = IJ.getImage();
	
			downscaleImages(label_img, ds_factor)
			def ds_labelimg = IJ.getImage();
			
			for (i = 0; i < listCrop.size(); i++) {
				def index = listCrop.get(i)
				X = Math.floor(index % 3) * W;
				Y = Math.floor(index/ 3) * H;
			
				// Create a rectangle annotation
				Roi square = new Roi(X, Y, W, H)
			
				//image
				ds_img.setRoi(square)
				IJ.run(ds_img, "Duplicate...", "title=${id}-${index}.tif")
				def imgA = IJ.getImage()
				dir = new File(unsortedDir, "/datasets/cellpose/train")
				dir.mkdirs()
				IJ.saveAs(imgA, "Tiff", "${dir}/${id}-${index}.tif")
	
				//label_image
				ds_labelimg.setRoi(square);
				IJ.run(ds_labelimg, "Duplicate...", "title=${id}-${index}_masks.tif");
				def imgB = IJ.getImage();
				dir = new File(unsortedDir, "/datasets/cellpose/train")
				dir.mkdirs()
				IJ.saveAs(imgB, "Tiff", "${dir}/${id}-${index}_masks.tif")
			
				imgA.close()
				imgB.close()
			}
			
		}
}
	
def downscaleImages(img, ds_factor) {
	IJ.run(img, "Scale...", "x=${ds_factor} y=${ds_factor} width=1080 height=1080 interpolation=None create");
}

def kartoffelGenerator(n_image, image_size, nuke_size, nuke_delta, density_array, savePath) {
	/*This function will create an image with random oval shapes to mimic a mask generated from annotations*/
	
	IJ.run("Set Measurements...", "area mean min redirect=None decimal=3")
	
	// Parameters
	double density_step = n_image / density_array.size()
	int density_index = 1
	
	// Function to get length with randomness
	def getLength = { int baseSize, int delta ->
	    int sign = (Math.random() > 0.5) ? 1 : -1
	    return baseSize + sign * delta * Math.random()
	}
	
	for (int c = 0; c < n_image; c++) {
	    int n
	    if (c < density_step * density_index) {
	        n = density_array[density_index - 1]
	        if (c == (int)(density_step * density_index) - 1) density_index++
	    }
	
	    // Create an empty image (TODO test in 16-bit on the cluster)
		IJ.setForegroundColor(255, 255, 255)
	    ImagePlus imgA = IJ.createImage("Untitled", "8-bit black", image_size, image_size, 1)
		imgA.show()
	    // Duplicate the image
	    ImagePlus imgB = new Duplicator().run(imgA)
		imgB.show()
	    int i = 0
	    while (i < n) {
	        double x = Math.random() * image_size
	        double y = Math.random() * image_size
	
	        double w = getLength(nuke_size, nuke_delta)
	        double h = getLength((int)w, nuke_delta)
	
	        // Specify oval ROI centered at (x,y) with width w and height h
	        IJ.run(imgA, "Specify...", "width=${w} height=${h} x=${x} y=${y} oval centered")
	
	        // Rotate the selection by a random angle
	        double angle = Math.random() * 360
	        IJ.run(imgA, "Rotate...", "angle=${angle}")
	
	        // Get statistics of the selection
	        ImageStatistics stats = imgA.getStatistics(Measurements.AREA | Measurements.MEAN | Measurements.MIN_MAX | Measurements.STD_DEV)
	
		    // check if surface of shape is at least 20 pixels 
		    if (stats.area >= 20 && stats.max != 255) {
		        IJ.run(imgA, "Fill", "slice")
		        i++
		    }
		}
	
	    // Combine the two stacks (images)
		IJ.run("Combine...", "stack1=DUP_Untitled stack2=Untitled");
		
	    // save the image
	    dir = new File(savePath)
		dir.mkdirs()
		IJ.saveAs("Tiff", "${savePath}/${c}.tif")

   		imgA.close()
   		imgB.close()
	}
}

import ij.*
import ij.gui.Roi
import ij.process.ImageProcessor
import ij.process.ImageStatistics
import ij.IJ
import ij.ImagePlus
import ij.io.DirectoryChooser
import ij.plugin.Duplicator
import ij.plugin.filter.Analyzer
import ij.measure.Measurements
import ij.plugin.ImageCalculator

import fr.igred.omero.*
import fr.igred.omero.roi.*
import ch.epfl.biop.ij2command.Rois2Labels

import omero.model.Shape
import omero.model.Rectangle
import omero.gateway.model.RectangleData
