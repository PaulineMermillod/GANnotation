close("*");
setForegroundColor(255, 255, 255);
run("Set Measurements...", "area mean min redirect=None decimal=3");

image_size = 512;
nuke_size = 30;
nuke_delta = 13;
n_image = 9;
density_array = newArray(20, 35, 50);

for (c = 0; c < n_image; c++) {
    density_index = floor(c * lengthOf(density_array) / n_image);
    print ("density_index = "+density_index);
    if (density_index >= lengthOf(density_array)) {
        density_index = lengthOf(density_array) - 1;
    }
    n = density_array[density_index];
	
    newImage("Untitled", "8-bit black", image_size, image_size, 1);
    run("Duplicate...", "ignore");

    i = 0;
    while (i < n) {
        x = random() * image_size;
        y = random() * image_size;

        w = getLength(nuke_size, nuke_delta);
        h = getLength(w, nuke_delta);

        run("Specify...", "width=" + w + " height=" + h + " x=" + x + " y=" + y + " oval centered");
        run("Rotate...", "angle=" + random() * 360);

        getStatistics(area, mean, min, max, std, histogram);

        if (max != 255) {
            run("Fill", "slice");
            i++;
        }
    }

    run("Combine...", "stack1=Untitled stack2=Untitled-1");
    saveAs("Tiff", "/home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets_512/pix2pix/group-81/test/" + c + ".tif");
    close("*");
}

function getLength(nuke_size, nuke_delta) {
    delta = -1;
    if (random() > 0.5) delta = 1;
    return nuke_size + delta * nuke_delta * random();
}
