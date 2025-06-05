/*
This script is sorting images from a directory "image_to_sort" to sub-directories created in the mean time.
Images in the original directory have been pre-processessed with dataset_from_omero's script and have tags such as : 
	- "_16bit.tif" --> copied in sub_dataset/cellpose/group_X
	- "_masks.tif" --> copied in sub_dataset/cellpose/group_X
	- "_comb.tif" --> copied in sub_dataset/pix2pix/group_X
	- "_RGB.tif" --> not copied
	- "_NB.tif" --> not copied
The number of sub-directories will depend of the number of images in the original directory.
For example, if you want 9 images per dir, be sure to have a number of images dividable by 9 and change the "currentIndex" value in the script

/!\ You must remove test images from image_to_sort before execute the script.


 */

def path = "/home/biop/local/repo_GAN/gan-for-annotations/datasets/"
def originalDir = new File("${path}images_to_sort/")
def outputDir = new File("${path}sub_datasets/")

def listId = [] as Set
def validTags = ["16bit", "masks", "comb"]

// Collecting image's id in list
originalDir.eachFile { file ->
    def parts = file.name.split('_')
    if (parts.size() < 2) return

    def imageId = parts[0]
    def imageTag = parts[1].replace(".tif", "")
    
    if (validTags.contains(imageTag)) {
        listId << imageId
    }
}

// Randomizeing ids in list
def listIdShuffled = listId.toList()
Collections.shuffle(listIdShuffled)
println "IDs mélangés : ${listIdShuffled}"

// Function to copy files
def copyFile = { File src, File dest ->
    if (!src.exists()) {
        println "Fichier non trouvé : ${src}"
    } else {
        dest.parentFile.mkdirs()
        src.withInputStream { is -> dest.withOutputStream { os -> os << is } }
        //println "Copié : ${src.name} -> ${dest.path}"
    }
}

// Creating directories 
def currentIndex = 9 // choose here the number of images per directories

while (currentIndex < listIdShuffled.size()) {
    def groupDirCellpose = new File(outputDir, "cellpose/group-${currentIndex}")
    def groupDirCellposeAugmented = new File(outputDir, "cellpose/group-${currentIndex}_augmented")
    def groupDirPix2pix = new File(outputDir, "pix2pix/group-${currentIndex}")
    groupDirCellpose.mkdirs()
    groupDirPix2pix.mkdirs()
    def imagesToCopy = listIdShuffled.subList(0, currentIndex)

    println "Création du groupe group-${currentIndex} avec ${imagesToCopy.size()} IDs"

	// Copying files in the right directory
    imagesToCopy.each { id ->
        def basePath = originalDir.path + "/"

        def file16bit = new File(basePath + "${id}_16bit.tif")
        def fileMasks = new File(basePath + "${id}_masks.tif")
        def fileComb = new File(basePath + "${id}_comb.tif")

        copyFile(file16bit, new File(groupDirCellpose, "${id}_16bit.tif"))
        copyFile(fileMasks, new File(groupDirCellpose, "${id}_masks.tif"))
        copyFile(file16bit, new File(groupDirCellposeAugmented, "${id}_16bit.tif"))
        copyFile(fileMasks, new File(groupDirCellposeAugmented, "${id}_masks.tif"))
        copyFile(fileComb, new File(groupDirPix2pix, "${id}_comb.tif"))
    }

    currentIndex += 9
}
