/*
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
import ij.io.DirectoryChooser

// Demander chemin vers datasets
def chooser = new DirectoryChooser("Select path to /cellpose/ (output of pix2pix)")
def path = chooser.getDirectory()
if (path == null) {
    println "Aucun dossier sélectionné. Script arrêté."
    return
}

def cellposeDirectory = new File(path)

// Parcourir les dossiers dans cellpose
for (file in cellposeDirectory.listFiles()) {
    if (file.isDirectory() && file.name.startsWith("pix2pix")) {
        def suffix = file.name.split('_')[1]
        def targetDir = new File(cellposeDirectory, "${suffix}/train/")
        if (!targetDir.exists()) targetDir.mkdirs()

        println "Traitement du dossier ${file.name} -> ${targetDir}"

        def completePath = new File(file, "test_latest/images/")
        println completePath
        if (!completePath.exists()) {
            println "Pas de sous-dossier images dans ${file.name}."
            continue
        }

        for (imageFile in completePath.listFiles()) {
            def imageName = imageFile.name
            def newName = imageName.tokenize('_')[0]

            if (imageName.contains("_fake")) {
                def imp = IJ.openImage(imageFile.getAbsolutePath())
                if (imp == null) {
                    println "Impossible d'ouvrir ${imageName}"
                    continue
                }
                IJ.run(imp, "16-bit", "")
                IJ.saveAs(imp, "Tiff", new File(targetDir, "${newName}.tif").getAbsolutePath())
                imp.close()
                println "Image ${imageName} -> ${newName}.tif copiée"

            } else if (imageName.contains("_real_A.png")) {
                def imp = IJ.openImage(imageFile.getAbsolutePath())
                if (imp == null) {
                    println "Impossible d'ouvrir ${imageName}"
                    continue
                }
                IJ.run(imp, "16-bit", "")
                IJ.setAutoThreshold(imp, "Default dark no-reset")
                imp.show()
                IJ.setThreshold(126, 255, "raw")
                IJ.run(imp, "Analyze Particles...", "show=[Count Masks] clear")
                def mask = IJ.getImage()
				mask.show()
                IJ.saveAs(mask, "Tiff", new File(targetDir, "${newName}_masks.tif").getAbsolutePath())
                
                // fermeture
                imp.changes = false
				mask.changes = false
                imp.close()
                mask.close()
                println "Masque ${imageName} -> ${newName}_masks.tif généré"
            }
        }

        /* Supprimer le dossier pix2pix_X après traitement
        file.listFiles().each { it.delete() }
        file.delete()
        println "Dossier ${file.name} supprimé après transfert."*/
    }
}

println "=== Script terminé ==="
