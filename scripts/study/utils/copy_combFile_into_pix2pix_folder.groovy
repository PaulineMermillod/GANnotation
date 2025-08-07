// Pathways
def path = "/home/biop/2.sub_datasets_GAN/cellpose/"
def pathToSort = "/home/biop/1.images_to_sort/"
def pix2pixBase = "/home/biop/2.sub_datasets_GAN/pix2pix/"

// Step 1 : List folders named with "group"
def listGroup = []
new File(path).eachDir { dir ->
    if (dir.name.contains("group")) {
        listGroup << dir.name
    }
}

// Step 2 : For each group, list "train" files named without "masks"
def mapGroupToFiles = [:] // Map<group, List<String>>
listGroup.each { group ->
    def cellposePath = new File("${path}/${group}/train/")
    def listFile = []
    if (cellposePath.exists()) {
        cellposePath.eachFile { file ->
            if (!file.name.contains("masks")) {
                // On enlève l'extension ici pour que ça corresponde à la partie [0] de comb
                def nameWithoutExt = file.name.takeWhile { it != '.' }
                listFile << nameWithoutExt
            }
        }
    }
    mapGroupToFiles[group] = listFile
}

// Step 3 : List images named with "comb" in "1.images_to_sort"
def listComb = []
new File(pathToSort).eachFile { file ->
    if (file.name.contains("comb")) {
        listComb << file
    }
}

// Step 4 : For each "comb" images, check if first split has a corresponding file in destination folder
listComb.each { file ->
    def parts = file.name.split("_")
    if (parts.size() < 1) return
    def baseName = parts[0]

    mapGroupToFiles.each { group, fileList ->
        if (fileList.contains(baseName)) {
            def destDir = new File("${pix2pixBase}/${group}")
            if (!destDir.exists()) {
                destDir.mkdirs()
            }

            // Copy file
            def destFile = new File(destDir, file.name)
            destFile.bytes = file.bytes
            println "Copié : ${file.name} vers ${destDir.path}"
        }
    }
}
