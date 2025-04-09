//files in folder 
#@File(style="directory" , value="/home/biop/local/training/Cellpose project/") dir
print(dir);
separator = "_";

fileList = getFileList(dir);
for (i = 0; i < fileList.length; i++) {
	current = fileList[i];
	parts = split(current, separator);
  	print(current);
}

// ouvrir l'image 
run("Select path", "inputfile=[/home/biop/local/repo GAN/data/raw/20210904_TL2_-_R04-C03-F4.tif]");
selectImage("20210904_TL2_-_R04-C03-F4.tif");

//setTool("rectangle") 9 rectangles of 240 ;
selectImage("20210904_TL2 - R04-C03-F4_sam_masks.tif");

imageWidth = 2160;
imageHeight = 2160;
W = 720;
H = 720;

for (i = 0; i < 9; i++) {
    Bx = Math.floor(i % 3) * W;
    By = Math.floor(i / 3) * H;
    
    // Affichage des coordonnées et dimensions
    print("Itération " + (i+1) + ": Bx = " + Bx + ", By = " + By + ", W = " + W + ", H = " + H);
    
    // Sélectionner la région correspondante dans l'image
    makeRectangle(Bx, By, W, H);
    
    // Vous pouvez ajouter des étapes supplémentaires pour traiter l'image dans cette région
    // Par exemple, analyser cette région ou appliquer un traitement spécifique
    // saveAs("Tiff", "output_" + (i+1) + ".tif"); // Enregistrer si nécessaire
}

//save l'image seule
saveAs("Tiff", "output_" + (i+1) + ".tif")

//combine

run("Combine...", "stack1=blobs-1.gif stack2=blobs.gif");

//save l'image combine
