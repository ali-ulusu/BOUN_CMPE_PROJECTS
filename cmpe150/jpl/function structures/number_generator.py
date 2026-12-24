def JPL_number_generator(str_number):
    str_list = [ch for ch in str_number]
    new_list = list()
    v = 0
    for ch in str_list[::-1]:
        if v == 4:
            new_list.append(",")
            new_list.append(ch)
            v = 1
        else:
            new_list.append(ch)
            v += 1
    new_list.reverse()
    return "".join(new_list)
