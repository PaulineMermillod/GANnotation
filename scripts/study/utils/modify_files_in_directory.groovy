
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


// === Parcourir et supprimer selon les critères ===
files.each { file ->
    if (file.isFile()) {
        def name = file.getName()
        
        if (name.contains("flows")) {
            println "Suppression du fichier : ${name}"
            file.delete()
        }
    }
}

println "Nettoyage terminé."

import ij.io.DirectoryChooser
import java.io.File
import ij.*
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
import groovy.io.FileType

