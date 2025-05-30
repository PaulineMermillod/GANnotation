#@File(style="directory" , value="/home/biop/local/repo_GAN/pytorch-CycleGAN-and-pix2pix/") dir
print(dir);
close("*");
fileList = getFileList(dir);
Array.print(fileList);

separator1 = "_";
separator2 = "."; //TODO split avec 2 séparateurs

for (n = 0; n < lengthOf( fileList ) ; n++) {
	file_name = fileList[n];
	print(file_name);
	path = dir+"/"+file_name;
	open(path);
	
	//selectImage(file_name);
	split_name = split(file_name, separator1);
	
	if (split_name[1]== "fake") {
		run("16-bit");
		saveAs("Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/sub_datasets/cellpose/group-81_augmented/"+split_name[0]+"_16.bit.tif");
		print(file_name+" copied");
		
		}else if (split_name[1]== "real" && split_name[2]== "A.png") {
			run("16-bit");
			setAutoThreshold("Default no-reset");
			setThreshold(126, 255, "raw");
			run("Analyze Particles...", "  show=[Count Masks] clear");
			saveAs("Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/sub_datasets/cellpose/group-81_augmented/"+split_name[0]+"_masks.tif");
			print(file_name+" copied");
	}
}
