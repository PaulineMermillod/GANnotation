/*
ce script va augmenter un dataset en tournant et inversant les images.
 */
 
def path = new DirectoryChooser("Choose the cellpose directory").getDirectory()
def cellposeDirectory = new File(path)

for (file in cellposeDirectory) {
    if (file.isDirectory() && file.name.startsWith("group")) {
        def groupPath = new File(cellposeDirectory, "${file}/train")
        groupPath.eachFile { img ->
        	if (img.isFile() && ! img.name.contains("masks")) {
        		def imgA = IJ.openImage("${groupPath}/${img}")
        		def imgBName = img.replace(".tif", "_masks.tif")
				def imgB = IJ.openImage("${groupPath}/${imgBName}")
				
				// ========= ROTATIONS =========
				def rot_imgA = imgA.duplicate()
				def rot_imgB = imgB.duplicate()
				
				[90, 180, 270].each { angle ->
					rot_imgA.show()
					IJ.run(rot_imgA, "Rotate...","angle=${angle} grid=1 interpolation=Bilinear")
					IJ.saveAs(rot_imgA, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/cellpose/group-9/train_classicAug//711070-3_rot${angle}_16bit.tif")
				    
					rot_imgB.show()
					IJ.run(rot_imgB, "Rotate...","angle=${angle} grid=1 interpolation=Bilinear")
					IJ.saveAs(rot_imgB, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/cellpose/group-9/train_classicAug/711070-3_rot${angle}_masks.tif")
					}
					
				// ========= FLIP HORIZONTAL + RE-ROTATIONS =========
				IJ.run(rot_imgA, "Flip Horizontally", "")
				IJ.saveAs(rot_imgA, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/cellpose/group-9/train_classicAug/711070-3_flip_16bit.tif")
				            
				IJ.run(rot_imgB, "Flip Horizontally", "")
				IJ.saveAs(rot_imgB, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/cellpose/group-9/train_classicAug/711070-3_flip_masks.tif")
				            
				// Re-appliquer rotations sur flipped
				index = 1
				
				[90, 180, 270].each { angle ->
					def angleIndex = index*angle
					IJ.run(rot_imgA, "Rotate...","angle=${angle} grid=1 interpolation=Bilinear")
				    IJ.saveAs(rot_imgA, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/cellpose/group-9/train_classicAug/711070-3_rot${angle}_hflip_rot${angle}_16bit.tif")
				                
					def re_rot_imgB = rot_imgB.duplicate()
					IJ.run(re_rot_imgB, "Rotate...","angle=${angle} grid=1 interpolation=Bilinear")
					IJ.saveAs(re_rot_imgB, "Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/cellpose/group-9/train_classicAug/711070-3_rot${angle}_hflip_rot${angle}_masks.tif")
					index = index + 1
					}
        	}
        }
        
        def suffix = file.name.split('-')[1]  // ex: "group-9"
        def targetDir = new File(cellposeDirectory, suffix)
        if (!targetDir.exists()) targetDir.mkdirs()



import fr.igred.omero.*
import ij.*
import ij.gui.Roi
import fr.igred.omero.roi.*
import ch.epfl.biop.ij2command.Rois2Labels
import ij.IJ
import ij.ImagePlus
import ij.process.ImageProcessor
import ij.WindowManager