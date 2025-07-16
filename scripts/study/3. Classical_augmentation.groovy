/*
Ce script augmente un dataset en appliquant rotations et flips sur les images 
et leurs masks associés (_masks.tif). 
Il crée des noms explicites : 
- _rot90, _rot180, _rot270
- _flip
- _flip_rot90, _flip_rot180, _flip_rot270

TODO rajouter la possibilité de choisir quel groupe on veut augmenter et pas automatiquement sur tous les groupes parce que ça prend un certain temps.
 */


def path = new DirectoryChooser("Choose the cellpose directory").getDirectory()
def cellposeDirectory = new File(path)

// Parcours des sous-dossiers group-*
cellposeDirectory.eachFile(FileType.DIRECTORIES) { dir ->
    if (dir.name.startsWith("group")) {
        def groupPath = new File(dir, "train")
        groupPath.eachFile(FileType.FILES) { img ->
        	count = 0
            if (!img.name.contains("masks") && img.name.endsWith(".tif")) {
                
                def imgA = IJ.openImage(img.getAbsolutePath())
                def imgBFile = new File(groupPath, img.name.replace(".tif", "_masks.tif"))
                
                if (!imgBFile.exists()) {
                    println "Pas de mask pour ${img.name}"
                    return
                }
                
                def imgB = IJ.openImage(imgBFile.getAbsolutePath())

                // ========== ROTATIONS ==========
                [90, 180, 270].each { angle ->
                    def rotA = imgA.duplicate()
                    def rotB = imgB.duplicate()
                    
                    IJ.run(rotA, "Rotate...", "angle=${angle} grid=1 interpolation=Bilinear")
                    IJ.run(rotB, "Rotate...", "angle=${angle} grid=1 interpolation=Bilinear")
                    
                    def newNameA = img.name.replace(".tif", "_rot${angle}.tif")
                    def newNameB = img.name.replace(".tif", "_rot${angle}_masks.tif")
                    
                    IJ.saveAs(rotA, "Tiff", new File(groupPath, newNameA).getAbsolutePath())
                    IJ.saveAs(rotB, "Tiff", new File(groupPath, newNameB).getAbsolutePath())
                }
                
                // ========== FLIP ==========
                def flipA = imgA.duplicate()
                def flipB = imgB.duplicate()
                
                IJ.run(flipA, "Flip Horizontally", "")
                IJ.run(flipB, "Flip Horizontally", "")
                
                def flipNameA = img.name.replace(".tif", "_flip.tif")
                def flipNameB = img.name.replace(".tif", "_flip_masks.tif")
                
                IJ.saveAs(flipA, "Tiff", new File(groupPath, flipNameA).getAbsolutePath())
                IJ.saveAs(flipB, "Tiff", new File(groupPath, flipNameB).getAbsolutePath())
                
                // ========== FLIP + RE-ROTATIONS ==========
                [90, 180, 270].each { angle ->
                    def reRotA = flipA.duplicate()
                    def reRotB = flipB.duplicate()
                    
                    IJ.run(reRotA, "Rotate...", "angle=${angle} grid=1 interpolation=Bilinear")
                    IJ.run(reRotB, "Rotate...", "angle=${angle} grid=1 interpolation=Bilinear")
                    
                    def newNameReA = img.name.replace(".tif", "_flip_rot${angle}.tif")
                    def newNameReB = img.name.replace(".tif", "_flip_rot${angle}_masks.tif")
                    
                    IJ.saveAs(reRotA, "Tiff", new File(groupPath, newNameReA).getAbsolutePath())
                    IJ.saveAs(reRotB, "Tiff", new File(groupPath, newNameReB).getAbsolutePath())
                }
                
                println "Fini pour ${img.name}"
                count = count + 1
            } 
        } 
    
		// ==== Réduction aléatoire si trop d'images ====
		def images = groupPath.listFiles().findAll { it.name.endsWith(".tif") && !it.name.contains("_masks") }
		if (images.size() > 90) {
		    println "Il y a ${images.size()} images. On réduit à 90 aléatoirement."
			images.shuffle()
			def toDelete = images.take(images.size() - 90)
		    toDelete.each { imgFile ->
		        def maskFile = new File(groupPath, imgFile.name.replace(".tif", "_masks.tif"))
		        imgFile.delete()
		        if (maskFile.exists()) maskFile.delete()
		        println "Supprimé ${imgFile.name} et son mask"
		    }
		} else {
		    println "Nombre d'images OK: ${images.size()}"
		}
    }
}
println "Done"

import ij.*
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
import groovy.io.FileType
import ij.io.DirectoryChooser
