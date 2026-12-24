# Image Processing with Python

An image-processing coursework project that works with grayscale PGM (P2) files using two-dimensional Python lists. The program reads an image, applies the requested operation and writes the transformed image without external image-processing dependencies.

## Features

- **PGM file I/O:** parse the supplied whitespace-separated header and pixel values, and serialize a matrix back to plain-text PGM.
- **Misalignment:** reverse odd-numbered columns.
- **Column sorting:** transpose the matrix, sort each column, and transpose back.
- **Border-aware row sorting:** identify black boundaries and sort row segments.
- **High-pass convolution:** zero-pad the input and apply a 3×3 kernel to emphasize local intensity changes.

## Files

- `Main.py` — complete supplied implementation and command-line dispatcher.
- `function structures/` — original exploratory helper implementations.
- `animals.pgm`, `lenna.pgm` — two supplied input images.
- Eight original reference PGM images, one per input/operation combination. Redundant generated copies are omitted.

## Run

Requires Python 3 and no additional packages. From this directory:

```bash
mkdir -p run-output
printf 'animals.pgm highpass run-output/animals_highpass.pgm\n' | python3 Main.py
```

Replace `highpass` with `misalign`, `sort_columns`, or `sort_rows_border` to choose another operation. Open the PGM output in a compatible image viewer.

## Validation

The supplied Main.py was run against both reference images for all four operations. Misalignment, column sorting and high-pass convolution matched all six reference images after ignoring whitespace differences in the PGM format. The two border-aware row-sorting results differed from their supplied reference images. The original source code is retained unchanged.
