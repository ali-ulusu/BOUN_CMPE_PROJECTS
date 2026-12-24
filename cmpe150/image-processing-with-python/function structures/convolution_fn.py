kernel = [
        [-1, -1, -1],
        [-1, 9, -1],
        [-1, -1, -1]
    ]

img_matrix1 = [
    [15, 14, 13, 12, 4],
    [10, 9, 8, 7 , 6],
    [20, 4, 3, 2, 1]
]

img_matrix2 = [
    [15, 14, 13, 12, 4, 13, 20, 25],
    [10, 0, 0 ,0, 9, 8, 7 , 6],
    [20, 4, 0, 3, 2, 0, 5, 3],
    [10, 8, 0, 0, 4, 1, 12, 2],
    [11, 5, 13, 0, 0, 0, 3, 1],
    [0, 5, 3, 2, 6, 0, 2, 1],
    [0, 0, 9, 8, 7, 6, 5, 4],
    [9, 8, 7, 6, 5, 4, 3, 0],
    [9, 8, 7, 6, 5, 4, 0, 0],
    [2,1,0,0,0,0,0,0],
    [0,0,0,0,0,0,0,0]
]
#gerekirse copy fonksiyonu oluşturulacak
def matrix_copy(inMatrix):
    copied_list = list()
    for el in inMatrix:
        if type(el) != type(list()):
            copied_list.append(el)
        else:
            temp_list = list()
            for el2 in el:
                temp_list.append(el2)
            copied_list.append(temp_list)
    return copied_list

def zero_padding(image_matrix):
    new_matrix = matrix_copy(image_matrix)
    height = len(new_matrix)
    width = len(new_matrix[1])
    for r in range(height):
        new_matrix[r] = [0] + new_matrix[r] + [0]
    zero_row = [[0 for _ in range(width+2)]]
    new_matrix =  zero_row + new_matrix + zero_row
    return new_matrix

def matrix_convolution_sum(matrix1, matrix2):
    sum = 0
    for i in range(len(matrix1)):
        for j in range(len(matrix1[0])):
            sum += matrix1[i][j]*matrix2[i][j]
    if sum > 255:
        sum = 255
    elif sum < 0:
        sum = 0
    return sum

def matrix_cut(row1_index,row2_index, column1_index, column2_index, matrix):
    matrix_part = list()
    for i in range(row1_index, row2_index):
        matrix_part_row = list()
        for j in range(column1_index, column2_index):
            matrix_part_row.append(matrix[i][j])
        matrix_part.append(matrix_part_row)
    return matrix_part

def convolution(image_matrix, kernel):
    height = len(image_matrix)
    width = len(image_matrix[1])
    new_matrix = list()
    zero_padded_matrix = zero_padding(image_matrix)
    for row in range(height):
        sublist = list()
        for column in range(width):
            sublist.append(matrix_convolution_sum(matrix_cut(row, row+3, column, column+3, zero_padded_matrix), kernel))
        new_matrix.append(sublist)
    return new_matrix

print(convolution(img_matrix2, kernel))


a = [[102, 71, 67, 70, 11], 
     [28, -6, 8, 14, 28], 
     [157, -14, -3, -7, -6]]