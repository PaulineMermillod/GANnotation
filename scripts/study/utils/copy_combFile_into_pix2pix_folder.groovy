// Définir les chemins
def path = "/home/biop/2.sub_datasets_GAN/cellpose/"
def pathToSort = "/home/biop/1.images_to_sort/"
def pix2pixBase = "/home/biop/2.sub_datasets_GAN/pix2pix/"

// Étape 1 : Lister les dossiers contenant "group"
def listGroup = []
new File(path).eachDir { dir ->
    if (dir.name.contains("group")) {
        listGroup << dir.name
    }
}

// Étape 2 : Pour chaque groupe, lister les fichiers de "train" qui ne contiennent pas "masks"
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

// Étape 3 : Lister les images contenant "comb" dans "1.images_to_sort"
def listComb = []
new File(pathToSort).eachFile { file ->
    if (file.name.contains("comb")) {
        listComb << file
    }
}

// Étape 4 : Pour chaque image "comb", vérifier si la première partie du nom correspond à un fichier dans un groupe
listComb.each { file ->
    def parts = file.name.split("_")
    if (parts.size() < 1) return
    def baseName = parts[0]

    mapGroupToFiles.each { group, fileList ->
        if (fileList.contains(baseName)) {
            // Créer le dossier de destination s'il n'existe pas
            def destDir = new File("${pix2pixBase}/${group}")
            if (!destDir.exists()) {
                destDir.mkdirs()
            }

            // Copier le fichier
            def destFile = new File(destDir, file.name)
            destFile.bytes = file.bytes
            println "Copié : ${file.name} vers ${destDir.path}"
        }
    }
}
