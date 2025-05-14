import fr.igred.omero.*
import ij.*
import ij.gui.Roi
import fr.igred.omero.roi.*
import ch.epfl.biop.ij2command.Rois2Labels
import ij.IJ
import ij.ImagePlus
import ij.WindowManager	

//OMERO

#@String(label="Username") USERNAME
#@String(label="Password", style='password', persist=false) PASSWORD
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

Client user_client = new Client()
user_client.connect(host, port, USERNAME, PASSWORD.toCharArray())


if (user_client.isConnected()){
	println "\nConnected to "+host
	
	try{
		
		switch (object_type){
			case "image":	
				processImage(user_client, user_client.getImage(id))
				break	
			case "dataset":
				processDataset(user_client, user_client.getDataset(id))
				break
			case "project":
				processProject(user_client, user_client.getProject(id))
				break
			case "well":
				processWell(user_client, user_client.getWells(id))
				break
			case "plate":
				processPlate(user_client, user_client.getPlates(id))
				break
			case "screen":
				processScreen(user_client, user_client.getScreens(id))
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


/**
 * Display image metadata and import the image in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		image_wpr : OMERO image
 * 
 * */
def processImage(user_client, image_wpr){
	def imageName = image_wpr.getName()
	def imp = image_wpr.toImagePlus(user_client)
	IPA(imp, imageName, image_wpr, user_client)
	
	
}


/**
 * Import all images from a dataset in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		dataset_wpr : OMERO dataset
 * 
 * */
def processDataset( user_client, dataset_wpr){
	dataset_wpr.getImages(user_client).each{ img_wpr ->
		processImage(user_client , img_wpr)
	}
}


/**
 * Import all images from a dataset in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		dataset_wpr : OMERO dataset
 * */


def processProject( user_client, project_wpr ){
	project_wpr.getDatasets().each{ dataset_wpr ->
		processDataset(user_client , dataset_wpr)
	}
}


/**
 * Import all images from a well in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		well_wpr_list : OMERO wells
 * 
 * */
def processWell(user_client, well_wpr_list){		
	well_wpr_list.each{ well_wpr ->				
		well_wpr.getWellSamples().each{			
			processImage(user_client, it.getImage())		
		}
	}	
}


/**
 * Import all images from a plate in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		plate_wpr_list : OMERO plates
 * 
 * */
def processPlate(user_client, plate_wpr_list){
	plate_wpr_list.each{ plate_wpr ->	
		processWell(user_client, plate_wpr.getWells(user_client))
	}
}


/**
 * Import all images from a screen in Fiji
 * 
 * inputs
 * 		user_client : OMERO client
 * 		screen_wpr_List : OMERO screens
 * 
 * */
def processScreen(user_client, screen_wpr_list){
	screen_wpr_list.each{ screen_wpr ->	
		processPlate(user_client, screen_wpr.getPlates())
	}
}


def IPA (imp, imageName, image_wpr, user_client){
	IJ.run("Close All", "")
	imp.show()
	rm.reset()
	X = imp.getWidth();
	Y = imp.getHeight();
	W = X / 3;
	H = Y / 3;
	id = image_wpr.getId()
	
	//select channel here
	IJ.run("Make Substack...", "channels=5");
	def substack = IJ.getImage();
	//Change the lookup table here
	//IJ.run(substack, "Gray", "");
	IJ.resetMinAndMax(substack);
	//pix2pix only support RGB images
	IJ.run(substack, "RGB Color", "");
	def rgbstack = IJ.getImage();
	substack.close();		
		   
	// load OMERO rois
	println "Loading existing OMERO-ROIs"
	def omeroRois = image_wpr.getROIs(user_client)
	// convert omero ROIs into ImageJ ROIs
	ROIWrapper.toImageJ(omeroRois).each{rm.addRoi(it)}
	
	//Roi2Labels + save
	IJ.selectWindow(rgbstack.getTitle())
	cs.run(Rois2Labels.class, true).get()
	def labels = IJ.getImage();
	//check bit depht to avoid loss of ROI selection
	if (mask_image.getBitDepth()==8) {
		IJ.setRawThreshold(mask_image, 1, 255);
	}else if(mask_image.getBitDepth()==16) {
		IJ.setRawThreshold(mask_image, 1, 65535)
	}
	IJ.run(labels, "Convert to Mask", "");
	IJ.run(labels, "RGB Color", "");

	for (i = 0; i < 9; i++) {
		globalIndex++
		X = Math.floor(i % 3) * W;
		Y = Math.floor(i / 3) * H;
		
		// CRéer une annotation rectangle
		Roi roi = new Roi(X, Y, W, H);
		
		//image A
		rgbstack.setRoi(roi)
		IJ.run(rgbstack, "Duplicate...", "title=${globalIndex}_A.tif")
		def imgA = IJ.getImage()
		IJ.saveAs(imgA, "Tiff", "/home/biop/local/repo_GAN/data/trainA/${globalIndex}_A.tif")

		//image B
		labels.setRoi(roi);
		IJ.run(labels, "Duplicate...", "title=${globalIndex}_B.tif");
		def imgB = IJ.getImage();
		IJ.saveAs(imgB, "Tiff", "/home/biop/local/repo_GAN/data/trainB/${globalIndex}_B.tif");
		
		//combine
		imgA.show()
		imgB.show()
		IJ.run("Combine...", "stack1=[${imgA.getTitle()}] stack2=[${imgB.getTitle()}]");
		def combImp = IJ.getImage();
		//IJ.saveAs(combImp, "Tiff", "/home/biop/local/repo_GAN/data/train/${globalIndex}_${id}.tif");
		IJ.saveAs(combImp, "Tiff", "/home/biop/local/repo_GAN/data/train/${globalIndex}.tif");
		//combImp = combImp.resize(512, 256, "none");
		//IJ.saveAs(combImp, "Tiff", "/home/biop/local/repo_GAN/data/resize/${globalIndex}.tif");
		combImp.show()
		
		//cleaning

	}
	
	//cleaning*/

	}