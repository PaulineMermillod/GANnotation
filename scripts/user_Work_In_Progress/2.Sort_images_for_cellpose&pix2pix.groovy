/*
This script is sorting images from a directory "image_to_sort" to sub-directories created in the mean time.
Images in the original directory have been pre-processessed with dataset_from_omero's script and have tags such as : 
	- "_16bit.tif" --> copied in sub_dataset/cellpose/train
	- "_masks.tif" --> copied in sub_dataset/cellpose/train
	- "_comb.tif" --> copied in sub_dataset/pix2pix/train
	- "_RGB.tif" --> not copied
	- "_NB.tif" --> not copied

 */

def originalDir = new File(new DirectoryChooser("Choose Ground Truth directory").getDirectory())
def outputDir = new File(originalDir.parentFile, "sub_datasets")
outputDir.mkdirs()

def listId = [] as Set

// Collecting image IDs
originalDir.eachFile { file ->
    def parts = file.name.split('_')
    if (parts.size() < 2) return

    listId << parts[0]
}

// Creating directories 
def groupDirCellpose = new File(outputDir, "cellpose/train")
def groupDirPix2pix = new File(outputDir, "pix2pix/train")
groupDirCellpose.mkdirs()
groupDirPix2pix.mkdirs()

// Function to copy files
def copyFile = { File src, File dest ->
    if (!src.exists()) {
        println "Fichier non trouvé : ${src}"
    } else {
        dest.parentFile.mkdirs()
        src.withInputStream { is -> dest.withOutputStream { os -> os << is } }
    }
}

// Copying files in the right directory
def cellposeTags = ["16bit.tif", "masks.tif"]

listId.each { id ->
	cellposeTags.each { tag ->
		def file = new File(originalDir.path + "/" + "${id}_${tag}")
		copyFile(file, new File(groupDirCellpose, "${id}_${tag}"))
	}
	def file = new File(originalDir.path + "/" + "${id}_" + "comb.tif")
	copyFile(file, new File(groupDirPix2pix, "${id}_" + "comb.tif"))
}

return

import ij.io.DirectoryChooser