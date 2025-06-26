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
				processImage(user_client, user_client.getImage(id))
				break	
			case "dataset":
				processDataset(user_client, user_client.getDataset(id))
				break
			case "project":
				processProject(user_client, user_client.getProject(id))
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
/*
size = map.size()
int sample = Math.ceil((percent / 100.0) * size)
println sample
*/


def IPA (imp, imageName, image_wpr, user_client, hashmap){
	IJ.run("Close All", "")
	imp.show()
	rm.reset()
	crop_size =  512 //CHANGE HERE the wanted size of the crop. Must be 128, 256, 512 etc
	ds = (crop_size*3)/imp.getWidth() //compute downscale factor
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
	
	//Roi2Labels
	IJ.selectWindow(imgRGB.getTitle())
	cs.run(Rois2Labels.class, true).get()
	def label_image = IJ.getImage();
	IJ.run("Duplicate...", " ");
	def mask_image = IJ.getImage();
	
	//check bit depht to avoid loss of ROI selection
	if (mask_image.getBitDepth()==8) {
		IJ.setRawThreshold(mask_image, 2, 255);
	}else if(mask_image.getBitDepth()==16) {
		IJ.setRawThreshold(mask_image, 2, 65535)
	}
	IJ.run(mask_image, "Convert to Mask", "");
	IJ.run(mask_image, "RGB Color", "");
	
	def listCrop = save4pix2pix (imgRGB, mask_image, ds, hashmap)
	println listCrop
	save4cellpose (img16bit, label_image, ds, listCrop)

}

def save4pix2pix(img, mask_image, ds_factor, hashmap){
	downscaleImages(img, ds_factor)
	def ds_img = IJ.getImage();
	downscaleImages(mask_image, ds_factor)
	def ds_maskimg = IJ.getImage();
	def listCrop = []//will contain the number of crop per image at each itteration --> to store no-empty crops
	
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
		int blackPixels = histogram[0] // Nombre de pixels blancs (valeur 255)
		println blackPixels
		double blackPixelsProportion = (double) blackPixels / crop_size**2
		println blackPixelsProportion
		if (blackPixelsProportion > 0.96) {
			continue
		}
		listCrop.add(i)
		globalIndex++
		hashmap.put(globalIndex,"${id}-${i}")
		
		IJ.saveAs(imgB, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/1.image_to_sort_512/${id}-${i}_NB.tif")
		
		//image
		ds_img.setRoi(square)
		IJ.run(ds_img, "Duplicate...", "title=${id}-${i}_RGB.tif")
		def imgA = IJ.getImage()
		IJ.saveAs(imgA, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/1.image_to_sort_512/${id}-${i}_RGB.tif")

		//combine
		imgA.show()
		imgB.show()
		IJ.run("Combine...", "stack1=[${imgA.getTitle()}] stack2=[${imgB.getTitle()}]");
		def combImg = IJ.getImage();
		IJ.saveAs(combImg, "Tiff", "//home/biop/local/repo_GAN/gan-for-annotations/datasets/1.image_to_sort_512/${id}-${i}_comb.tif");
		combImg.show()
		
		imgA.close()
		imgB.close()
	}
	
	return listCrop
}

def save4cellpose(img, label_img, ds_factor, listCrop){
	downscaleImages(img, ds_factor)
	def ds_img = IJ.getImage();
	
	downscaleImages(label_img, ds_factor)
	def ds_labelimg = IJ.getImage();
	
	for (i = 0; i < listCrop.size(); i++) {
		def index = listCrop.get(i)
		//int nbitt = Math.floor(index +1)
		X = Math.floor(index % 3) * W;
		Y = Math.floor(index/ 3) * H;
		
		// CRéer une annotation rectangle
		Roi square = new Roi(X, Y, W, H);
		
		//image
		ds_img.setRoi(square)
		IJ.run(ds_img, "Duplicate...", "title=${id}-${index}.tif")
		def imgA = IJ.getImage()
		IJ.saveAs(imgA, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/1.image_to_sort_512/${id}-${index}_16bit.tif")

		//label_image
		ds_labelimg.setRoi(square);
		IJ.run(ds_labelimg, "Duplicate...", "title=${id}-${index}_masks.tif");
		def imgB = IJ.getImage();
		IJ.saveAs(imgB, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/1.image_to_sort_512/${id}-${index}_masks.tif")
		
		imgA.close()
		imgB.close()
		
	}
}

def downscaleImages(img, ds_factor) {
	IJ.run(img, "Scale...", "x=${ds_factor} y=${ds_factor} width=1080 height=1080 interpolation=None create");
}

