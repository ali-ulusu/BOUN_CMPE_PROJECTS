def string_format_checker(in_str):
    if "-" in in_str[1:-1]:
        return False
    elif len(in_str[1:-1]) > 10000:
        return False
    return True
print(string_format_checker("---"))
print(string_format_checker("-"))
print(string_format_checker("-a-"))
print(string_format_checker("-abbb-"))
print(string_format_checker("-ab-bb-"))
