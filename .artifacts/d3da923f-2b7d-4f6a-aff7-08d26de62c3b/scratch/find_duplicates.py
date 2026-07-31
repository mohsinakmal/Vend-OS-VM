import os

def find_duplicates(directory):
    files = os.listdir(directory)
    names = {}
    for f in files:
        name, ext = os.path.splitext(f)
        if name in names:
            names[name].append(f)
        else:
            names[name] = [f]

    duplicates = {name: extensions for name, extensions in names.items() if len(extensions) > 1}
    return duplicates

res_dir = r"C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/res"
for root, dirs, files in os.walk(res_dir):
    if files:
        dups = find_duplicates(root)
        if dups:
            print(f"Duplicates in {root}:")
            for name, filenames in dups.items():
                print(f"  {name}: {', '.join(filenames)}")

