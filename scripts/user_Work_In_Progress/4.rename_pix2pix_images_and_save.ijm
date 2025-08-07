/*
This script will help you to organize your dataset after having generate the artificial part of your dataset with pix2pix:
Pix2pix will save your "generated data" in a folder ./pix2pix_model_finetuned/test_latest/images where you told it to save, by default "/your/path/to/datasets/cellpose"
This folder will contain 3 images : 
- id_real_A	--> the masks generated with kartoffelGenerator
- id_real_B	--> the empty black image to help pix2pix
- id_fake_B	--> the artificial image generated from the mask

This script will move id_real_A and id_fake_B into "/your/path/to/datasets/cellpose/train" and will transform the mask image in a label image, mandatory for Cellpose training.
 */

dir = "/home/biop/local/repo_GAN/gan-for-annotations/datasets/datasets/cellpose/"
savePath = dir + "pix2pix_model_finetuned/test_latest/images/"
close("*");
fileList = getFileList(savePath);
Array.print(fileList);

separator1 = "_";
separator2 = "."; //TODO split avec 2 séparateurs

for (n = 0; n < lengthOf( fileList ) ; n++) {
	close("*");
	file_name = fileList[n];
	print(file_name);
	path = savePath+file_name;
	open(path);
	
	//selectImage(file_name);
	split_name = split(file_name, separator1);
	
	if (split_name[1]== "fake") {
		run("16-bit");
		saveAs("Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/datasets/cellpose/train/"+split_name[0]+".tif");
		print(file_name+" copied");
		
		}else if (split_name[1]== "real" && split_name[2]== "A.png") {
			run("16-bit");
			setAutoThreshold("Default no-reset");
			setThreshold(1, 255, "raw");
			run("Analyze Particles...", "  show=[Count Masks] clear");
			saveAs("Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/datasets/cellpose/train/"+split_name[0]+"_masks.tif");
			print(file_name+" copied");
	}
}
