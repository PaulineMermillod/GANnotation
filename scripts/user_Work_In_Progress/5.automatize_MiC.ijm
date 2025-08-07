close("*");
//Ground truth directory
gtDir = getDirectory("Choose ground truth directory");
gtFiles = getFileList(gtDir);

//Test directory
testDir = getDirectory("Choose test directory");
testFiles = getFileList(testDir);

// Check if directories have same number of images
if (gtFiles.length != testFiles.length) {
    exit("Mismatch: directories must have the same number of images");
}

for (i = 0; i < gtFiles.length; i++) {
	close("*");
    testPath = testDir + testFiles[i];    
    gtPath = gtDir + gtFiles[i];

    open(testPath);
    testTitle = getTitle();

    open(gtPath);
    gtTitle = getTitle();

    //MiC
	run("Mask instant Comparator",
			            "truth_mask_path=["+testTitle+"] " +
			            "test_mask_path=["+gtTitle+"] " +
	"pixel object_(iou=0.5) object_(varying_iou) minimum_iou_threshold=0.50 maximum_iou_threshold=1 increment_of_iou_threshold=0.05 show_summary_graph minimum_size_for_objects=0 minimum_distance_to_border=0");	    

}
//saveAs("Results", "/home/biop/local/repo_GAN/gan-for-annotations/results/IoU_thresholds_GT_group9woGAN.csv");

print("Done");
