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
	if (split_name[2]== "real" && split_name[3]== "A.png") {
		run("8-bit");
		setAutoThreshold("Default no-reset");
		setThreshold(126, 255, "raw");
		run("Analyze Particles...", "  show=[Count Masks] clear");
		split_extension = split(file_name, separator2);
		saveAs("Tiff", dir+"/"+split_name[1]+"_masks.tif");
		File.delete(path);
		print(file_name+" removed");
		}else if (split_name[2]== "fake") {
			saveAs("Tiff", dir+"/"+split_name[1]+".tif");
			File.delete(path);
			print(file_name+" removed");
		}else{
			File.delete(path);
			print(file_name+" removed");
		}
}
