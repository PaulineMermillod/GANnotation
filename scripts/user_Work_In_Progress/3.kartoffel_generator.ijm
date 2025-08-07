close("*");
//#@File(style="directory" , value="/home/biop/local/") dir
setForegroundColor(255, 255, 255);
run("Set Measurements...", "area mean min redirect=None decimal=3");

image_size = 256;
nuke_size = 15;
nuke_delta = 10;
n_image = 10;
density_array = newArray(20, 25, 30, 35, 40); // wanted densities. Tips : stay in range 10 ~ 50
density_step = n_image/lengthOf(density_array);
density_index = 1;

for (c = 0; c < n_image ; c++) {
	if (c < density_step*density_index) {
        n = density_array[density_index-1];
        if (c==density_step*density_index-1) density_index++;
	}
	
	newImage("Untitled", "8-bit black", image_size, image_size, 1);
	run("Duplicate...", "ignore");
	
	
	i=0;
	while (i<n) {
			
		x = random() * image_size;
		y = random() * image_size;
		
		w = getLength(nuke_size, nuke_delta);
		h = getLength(w, nuke_delta);
			
		run("Specify...", "width="+w+" height="+h+" x="+x+" y="+y+" oval centered");
		run("Rotate...", "  angle="+random()*360);
			
		getStatistics(area, mean, min, max, std, histogram);
			
		if (max != 255 ) {
			run("Fill", "slice");
			i++;
		}
	}
		
	run("Combine...", "stack1=Untitled stack2=Untitled-1");
	//saveAs("Tiff", "/home/biop/local/repo_GAN/pytorch-CycleGAN-and-pix2pix/datasets/group-81/test/"+c+".tif");
	//close("*");
}


function getLength(nuke_size, nuke_delta){
	delta = -1;
	if (random()>0.5) delta = 1;
	return  nuke_size + delta * nuke_delta * random();
}