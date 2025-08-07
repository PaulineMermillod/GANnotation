def path = new DirectoryChooser("Choisir le dossier à nettoyer").getDirectory()
def dir = new File(path)

if (!dir.exists()) {
    println "Le dossier n'existe pas."
    return
}

// List files
def files = dir.listFiles()
if (files == null || files.length == 0) {
    println "Pas de fichiers dans ce dossier."
    return
}

// Go through files and modify them only if they are namd yith *_masks.tif
for (image in files) {
    def name = image.getName()

    if (name.endsWith("_masks.tif") && !name.startsWith("711")) {
        def imp = IJ.openImage("${dir}/${name}")
        if (imp == null) {
            println "Impossible d’ouvrir l’image ${name}"
            continue
        }

        IJ.setAutoThreshold(imp, "Default dark no-reset")
        imp.show()
        IJ.setThreshold(126, 255, "raw")
        IJ.run(imp, "Analyze Particles...", "show=[Count Masks] clear")

        def mask = IJ.getImage()
        mask.show()
        IJ.saveAs(mask, "Tiff", "${dir}/${name}")

        imp.changes = false
        imp.close()
        mask.changes = false
        mask.close()
    }

    // Delete files named with "flows"
    if (name.contains("flows")) {
        println "Suppression du fichier : ${name}"
        image.delete()
    }
}

println "Done"

import ij.io.DirectoryChooser
import java.io.File
import ij.*
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
import groovy.io.FileType

