img_matrix = [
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

list1 = [0,1,2,3,4,5,6,7,8]
list2 = ["a","b","c"]

def swap_list_elements(list1, list2, beginning_index, last_index):
    j = 0
    for i in range(beginning_index, last_index):
        list1[i] = list2[j]
        j += 1


def sort_rows_border(image_matrix):
    height = len(image_matrix)
    width = len(image_matrix[0])
    for row in range(height):
        will_sort = True
        last_zero_index = -1
        for column in range(width):
            if image_matrix[row][column] == 0 or column == width-1:
                if will_sort == True:
                    if image_matrix[row][column] == 0:
                        list1 = sorted(image_matrix[row][last_zero_index+1:column])
                        swap_list_elements(image_matrix[row], list1, last_zero_index+1, column)
                    else:
                        list1 = sorted(image_matrix[row][last_zero_index+1: column+1])
                        swap_list_elements(image_matrix[row], list1, last_zero_index+1, column+1)
                    will_sort = False
                else:
                    continue
            elif image_matrix[row][column] != 0:
                if will_sort == True:
                    continue
                else:
                    last_zero_index = column-1
                    will_sort = True
    return image_matrix

print(sort_rows_border(img_matrix))

a= [[4, 12, 13, 13, 14, 15, 20, 25],
     [10, 0, 0, 0, 6, 7, 8, 9],
     [4, 20, 0, 2, 3, 0, 3, 5], 
     [8, 10, 0, 0, 1, 2, 4, 12], 
     [5, 11, 13, 0, 0, 0, 1, 3], 
     [0, 2, 3, 5, 6, 0, 1, 2], 
     [0, 0, 4, 5, 6, 7, 8, 9], 
     [3, 4, 5, 6, 7, 8, 9, 0], 
     [4, 5, 6, 7, 8, 9, 0, 0], 
     [1, 2, 0, 0, 0, 0, 0, 0], 
     [0, 0, 0, 0, 0, 0, 0, 0]]