def path = "/home/biop/local/repo_GAN/gan-for-annotations/datasets/"
def originalDir = new File("${path}images_to_sort/")
def outputDir = new File("${path}sub_datasets/")

def listId = [] as Set
def validTags = ["16bit", "masks", "comb"]

// Collecte des IDs uniques
originalDir.eachFile { file ->
    def parts = file.name.split('_')
    if (parts.size() < 2) return

    def imageId = parts[0]
    def imageTag = parts[1].replace(".tif", "")
    
    if (validTags.contains(imageTag)) {
        listId << imageId
    }
}

// Mélange aléatoire des IDs
def listIdShuffled = listId.toList()
Collections.shuffle(listIdShuffled)
println "IDs mélangés : ${listIdShuffled}"

// Fonction utilitaire de copie de fichier
def copyFile = { File src, File dest ->
    if (!src.exists()) {
        println "Fichier non trouvé : ${src}"
    } else {
        dest.parentFile.mkdirs()
        src.withInputStream { is -> dest.withOutputStream { os -> os << is } }
        //println "Copié : ${src.name} -> ${dest.path}"
    }
}

// Paramètres de groupe
def currentIndex = 9

while (currentIndex < listIdShuffled.size()) {
    def groupDirCellpose = new File(outputDir, "cellpose/group-${currentIndex}")
    def groupDirPix2pix = new File(outputDir, "pix2pix/group-${currentIndex}")
    groupDirCellpose.mkdirs()
    groupDirPix2pix.mkdirs()
    def imagesToCopy = listIdShuffled.subList(0, currentIndex)

    println "Création du groupe group-${currentIndex} avec ${imagesToCopy.size()} IDs"

    imagesToCopy.each { id ->
        def basePath = originalDir.path + "/"

        def file16bit = new File(basePath + "${id}_16bit.tif")
        def fileMasks = new File(basePath + "${id}_masks.tif")
        def fileComb = new File(basePath + "${id}_comb.tif")

        copyFile(file16bit, new File(groupDirCellpose, "${id}_16bit.tif"))
        copyFile(fileMasks, new File(groupDirCellpose, "${id}_masks.tif"))
        copyFile(fileComb, new File(groupDirPix2pix, "${id}_comb.tif"))
    }

    currentIndex += 9
}
