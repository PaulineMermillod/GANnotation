def path = "/home/biop/local/repo_GAN/gan-for-annotations/datasets/"
def originalDir = new File("${path}images_to_sort/")
def outputDir = new File("${path}sub_datasets/")

def listId = []
def listTag = []

//add every file id in a list
for (file in originalDir.listFiles()) {

    def parts = file.name.split('_')
    def imageId = "${parts[0]}"
    def imageTag = "${parts[1]}"
    if (!listId.contains(imageId)) {
        listId << imageId
    }
    if (!listTag.contains(imageTag)) {
        listTag << imageTag
    }
}

// Mélange aléatoire des fichiers
Collections.shuffle(listId)
println listId
println listTag

//fonction pour copier un fichier dans un dossier 
def copyFile = {pathFile, pathFileDest ->
	...
}

def groupSize = 9
def currentIndex = 0

while (currentIndex < listId.size()) {
    def groupDir = new File(outputDir, "group-${currentIndex}")
    groupDir.mkdirs()

    println "Create directory ${groupDir} with ${currentIndex} images "

	// Déterminer quelles images copier (en ignorant les 9 premières)
    def startIndex = 9 // TODO les 9 premières images sont les images test et ne doivent pas être mélangées aux train
    def endIndex = Math.min(startIndex + currentIndex, listId.size()) //endIndex ne doit pas dépasser la size listId (peut etre inutile)
    def imagesToCopy = listId.subList(startIndex, endIndex) 
    
    for (id in imagesToCopy) {
    	copyFiles(""path+originalDir+id+"_16bit.tif", ""path+outputDir+"cellpose/group-${currentIndex}"+id"")
    	copyFiles(""path+originalDir+id+"_masks.tif", ""path+outputDir+"cellpose/group-${currentIndex}"+id"")
    	copyFiles(""path+originalDir+id+"_comb.tif", ""path+outputDir+"pix2pix/group-${currentIndex}"+id"")
		//mettre des messages d'erreur si les path ne mennent à rien 
    }
    
    currentIndex += 9
}
