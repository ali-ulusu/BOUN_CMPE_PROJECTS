def number_format_checker(in_str):
    if in_str == "0":
        return True
    elif in_str.startswith("0"):
        return False
    elif in_str.endswith(","):
        return False
    if len(in_str) <= 4:
        if "," in in_str:
            return False
        else:
            return True if in_str.isdigit() else False
    else:
        digit_list = in_str.split(",")
        for digits in digit_list[1:]:
            if len(digits) != 4:
                return False
            else:
                if not digits.isdigit():
                    return False
        if len(digit_list[0]) > 4:
            return False
        else:
            if len(in_str.replace(",","")) > 10:
                return False
            return True if digit_list[0].isdigit() else False

print(f"0 : {number_format_checker("0")}")
print(f"123, : {number_format_checker("123,")}")
print(f"1,234 : {number_format_checker("1,234")}")
print(f"1a : {number_format_checker("1a")}")
print(f"1234,5678 : {number_format_checker("1234,5678")}")
print(f"12345,5678 : {number_format_checker("12345,5678")}")
print(f"1,2345 : {number_format_checker("1,2345")}")
print(f"1,2er3 : {number_format_checker("1,2er3")}")
print(f"a,0000 : {number_format_checker("a,0000")}")
print(f"011 : {number_format_checker("011")}")
print(f"01,1234 : {number_format_checker("01,1234")}")
print(f"12345 : {number_format_checker("12345")}")
print(f"1234aaa5 : {number_format_checker("12345")}")
print(f"112,3456,7890 : {number_format_checker("112,3456,7890")} ")
print(f"12,3456,7890 : {number_format_checker("12,3456,7890")} ")
print(f"1234567890 : {number_format_checker("1234567890")}")