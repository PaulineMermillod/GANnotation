/*
Script Groovy pour Fiji/ImageJ
Transfère les images générées par pix2pix dans le dossier train de cellpose.

- Attend un dossier datasets/cellpose
- Pour chaque dossier pix2pix_X :
    - Renomme les images en enlevant le suffixe
    - Sauvegarde en TIFF
    - Génère les masques pour les "_real_A.png"
    - Copie dans datasets/cellpose/group-X
    - Supprime le dossier pix2pix_X après traitement
*/

import ij.IJ
import ij.io.Opener

// Demander chemin vers datasets
def path2dataset = new File(new DirectoryChooser("Select path to /datasets/").getDirectory())
def cellposeDirectory = new File(path2dataset, "cellpose")

// S'assurer que le dossier existe
if (!cellposeDirectory.exists()) {
    println "Erreur : dossier ${cellposeDirectory} n'existe pas."
    return
}

// Parcourir les dossiers dans cellpose
cellposeDirectory.eachFile { file ->
    if (file.isDirectory() && file.name.startsWith("pix2pix")) {
        def suffix = file.name.split('-')[1]  // ex: "group-9"
        def targetDir = new File(cellposeDirectory, suffix)
        if (!targetDir.exists()) targetDir.mkdirs()

        println "Traitement du dossier ${file.name} -> ${targetDir}"

        // Parcourir les fichiers dans le dossier pix2pix_X
        file.eachFile { imageFile ->
            def imageName = imageFile.name
            def baseName = imageName.tokenize('_')[0]

            if (imageName.contains("_fake")) {
                // ouvrir et sauvegarder image
                def imp = IJ.openImage(imageFile.getAbsolutePath())
                IJ.run(imp, "16-bit", "")
                IJ.saveAs(imp, "Tiff", new File(targetDir, "${baseName}_16bit.tif").getAbsolutePath())
                imp.close()
                println "Image ${imageName} -> ${baseName}.tif copiée"

            } else if (imageName.contains("_real_A.png")) {
                // ouvrir, umasker et sauvegarder
                def imp = IJ.openImage(imageFile.getAbsolutePath())
                IJ.run(imp, "16-bit", "")
                IJ.setAutoThreshold(imp, "Default no-reset")
                IJ.setThreshold(126, 255, "raw")
                IJ.run(imp, "Analyze Particles...", "show=[Count Masks] clear")
                IJ.saveAs(imp, "Tiff", new File(targetDir, "${baseName}_masks.tif").getAbsolutePath())
                imp.close()
                println "Masque ${imageName} -> ${baseName}_masks.tif généré"
            }
        }

        // Supprimer le dossier pix2pix_X après traitement
        file.eachFile { it.delete() }
        file.delete()
        println "Dossier ${file.name} supprimé après transfert."
    }
}

println "=== Script terminé ==="
