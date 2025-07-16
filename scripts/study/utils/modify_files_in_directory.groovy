import ij.io.DirectoryChooser
import java.io.File
import ij.*
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
import groovy.io.FileType

// === Choisir le répertoire ===
def path = new DirectoryChooser("Choisir le dossier à nettoyer").getDirectory()
def dir = new File(path)

if (!dir.exists()) {
    println "Le dossier n'existe pas."
    return
}

// === Lister les fichiers ===
def files = dir.listFiles()
if (files == null || files.length == 0) {
    println "Pas de fichiers dans ce dossier."
    return
}

// ==== Réduction aléatoire si trop d'images ====
def images = dir.listFiles().findAll { it.name.endsWith(".tif") && !it.name.contains("_masks") }
if (images.size() > 90) {
    println "Il y a ${images.size()} images. On réduit à 90 aléatoirement."
    def toDelete = images.sort{ Math.random() }.take(images.size() - 90)
    toDelete.each { imgFile ->
        def maskFile = new File(dir, imgFile.name.replace(".tif", "_masks.tif"))
        imgFile.delete()
        if (maskFile.exists()) maskFile.delete()
        println "Supprimé ${imgFile.name} et son mask"
    }
} else {
    println "Nombre d'images OK: ${images.size()}"
}
/*
// === Parcourir et supprimer selon les critères ===
files.each { file ->
    if (file.isFile()) {
        def name = file.getName()
        
        if (name.contains("flows") || !name.contains("711")) {
            println "Suppression du fichier : ${name}"
            file.delete()
        }
        if (name.contains("16bit")) {
            file.name.replace("_16bit", "")
        }
    }
}*/

println "Nettoyage terminé."
