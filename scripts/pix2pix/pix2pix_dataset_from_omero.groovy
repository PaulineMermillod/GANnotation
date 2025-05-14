import fr.igred.omero.*
import ij.*
import ij.gui.Roi
import fr.igred.omero.roi.*
import ch.epfl.biop.ij2command.Rois2Labels
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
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
map = new HashMap<>() //key = global index, value = imageId_i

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
def processImage(user_client, image_wpr){
	def imageName = image_wpr.getName()
	def imp = image_wpr.toImagePlus(user_client)
	IPA(imp, imageName, image_wpr, user_client, map)
	
	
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


def IPA (imp, imageName, image_wpr, user_client, hashmap){
	IJ.run("Close All", "")
	imp.show()
	rm.reset()
	ds = 0.4 //downscale factor
	X = imp.getWidth() * ds;
	Y = imp.getHeight() * ds;
	W = X / 3;
	H = Y / 3;
	id = image_wpr.getId()
	
	//select channel here
	IJ.run("Make Substack...", "channels=5");
	def img16bit = IJ.getImage();
	//IJ.run(img16bit, "Gray", ""); //Change the lookup table here
	IJ.resetMinAndMax(img16bit);
	IJ.run(img16bit, "RGB Color", ""); //pix2pix only support RGB images
	def imgRGB = IJ.getImage();
	
	// load OMERO rois
	println "Loading existing OMERO-ROIs"
	def omeroRois = image_wpr.getROIs(user_client)
	ROIWrapper.toImageJ(omeroRois).each{rm.addRoi(it)} // convert omero ROIs into ImageJ ROIs
	
	//Roi2Labels + save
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
	
	def listId = save4pix2pix (imgRGB, mask_image, ds, hashmap)
	
	save4cellpose (img16bit, label_image, ds, listId)

}

def save4pix2pix(img, mask_image, ds_factor, hashmap){
	downscaleImages(img, ds_factor)
	def ds_img = IJ.getImage();
	downscaleImages(mask_image, ds_factor)
	def ds_maskimg = IJ.getImage();
	def listId = []//will contain the number of crop per image at each itteration
	
	for (i = 0; i < 9; i++) {

		X = Math.floor(i % 3) * W;
		Y = Math.floor(i / 3) * H;
		
		// CRéer une annotation rectangle
		Roi square = new Roi(X, Y, W, H);

		//mask_image
		ds_maskimg.setRoi(square);
		IJ.run(ds_maskimg, "Duplicate...", "title=${globalIndex}_B.tif");
		def imgB = IJ.getImage();
		
		//check if crop contain enough nuclei
		ImageProcessor ip = imgB.getProcessor()
		int[] histogram = ip.getHistogram()
		int whitePixels = histogram[255] // Nombre de pixels blancs (valeur 255)
		if (whitePixels < 2500) {
			continue
		}
		listId.add(i)
		globalIndex++
		hashmap.put(globalIndex,"${id}_${i}")
		
		IJ.saveAs(imgB, "Tiff", "/home/biop/local/repo_GAN/pytorch-CycleGAN-and-pix2pix/datasets/new_dataset/B/${globalIndex}_B.tif");
		
		//image
		ds_img.setRoi(square)
		IJ.run(ds_img, "Duplicate...", "title=${globalIndex}_A.tif")
		def imgA = IJ.getImage()
		IJ.saveAs(imgA, "Tiff", "/home/biop/local/repo_GAN/pytorch-CycleGAN-and-pix2pix/datasets/new_dataset/A/${globalIndex}_A.tif")

		//combine
		imgA.show()
		imgB.show()
		IJ.run("Combine...", "stack1=[${imgA.getTitle()}] stack2=[${imgB.getTitle()}]");
		def combImg = IJ.getImage();
		IJ.saveAs(combImg, "Tiff", "/home/biop/local/repo_GAN/pytorch-CycleGAN-and-pix2pix/datasets/new_dataset/train/${globalIndex}.tif");
		combImg.show()
		
		imgA.close()
		imgB.close()
	}
	
	return listId
}

def save4cellpose(img, label_img, ds_factor, listId){
	downscaleImages(img, ds_factor)
	def ds_img = IJ.getImage();
	
	downscaleImages(label_img, ds_factor)
	def ds_labelimg = IJ.getImage();
	
	for (i = 0; i < listId.size(); i++) {
		def index = listId.get(i)
		//int nbitt = Math.floor(index +1)
		X = Math.floor(index % 3) * W;
		Y = Math.floor(index/ 3) * H;
		
		// CRéer une annotation rectangle
		Roi square = new Roi(X, Y, W, H);
		
		//image
		ds_img.setRoi(square)
		IJ.run(ds_img, "Duplicate...", "title=${id}_${index}.tif")
		def imgA = IJ.getImage()
		IJ.saveAs(imgA, "Tiff", "/home/biop/local/training/Cellpose project/8_/cellpose-training/train/${id}_${index}.tif")

		//label_image
		ds_labelimg.setRoi(square);
		IJ.run(ds_labelimg, "Duplicate...", "title=${id}_${index}_mask.tif");
		def imgB = IJ.getImage();
		IJ.saveAs(imgB, "Tiff", "/home/biop/local/training/Cellpose project/8_/cellpose-training/train/${id}_${index}_masks.tif")
		
		imgA.close()
		imgB.close()
		
	}
}

def downscaleImages(img, ds_factor) {
	IJ.run(img, "Scale...", "x=${ds_factor} y=${ds_factor} width=1080 height=1080 interpolation=None create");
}

