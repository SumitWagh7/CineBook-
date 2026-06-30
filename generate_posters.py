import os
import subprocess
import sys

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    print("Installing Pillow library...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "Pillow"])
    from PIL import Image, ImageDraw, ImageFont

def create_poster(title, filename, start_color, end_color):

    width, height = 600, 900

    image = Image.new("RGB", (width, height))
    draw = ImageDraw.Draw(image)

    for y in range(height):

        r = int(start_color[0] + (end_color[0] - start_color[0]) * (y / height))
        g = int(start_color[1] + (end_color[1] - start_color[1]) * (y / height))
        b = int(start_color[2] + (end_color[2] - start_color[2]) * (y / height))
        draw.line([(0, y), (width, y)], fill=(r, g, b))

    draw.rectangle([20, 20, width-20, height-20], outline=(255, 255, 255, 100), width=3)

    font = ImageFont.load_default()

    words = title.split()
    y_text = height // 2.5
    for word in words:

        text_img = Image.new('RGBA', (300, 50), (0,0,0,0))
        text_draw = ImageDraw.Draw(text_img)
        text_draw.text((10, 10), word.upper(), fill=(255, 255, 255, 255), font=font)

        scaled_text = text_img.resize((len(word) * 35, 60), Image.Resampling.NEAREST)
        image.paste(scaled_text, ((width - scaled_text.width) // 2, int(y_text)), scaled_text)
        y_text += 70

    details = "NOW SHOWING - EXCLUSIVE PRESENTS"
    text_img = Image.new('RGBA', (300, 30), (0,0,0,0))
    text_draw = ImageDraw.Draw(text_img)
    text_draw.text((10, 10), details, fill=(255, 255, 255, 200), font=font)
    scaled_details = text_img.resize((350, 25), Image.Resampling.NEAREST)
    image.paste(scaled_details, ((width - scaled_details.width) // 2, height - 80), scaled_details)

    output_dir = "D:/movie-booking/uploads/posters/"
    if not os.path.exists(output_dir):
        os.makedirs(output_dir)

    filepath = os.path.join(output_dir, filename)
    image.save(filepath, "JPEG")
    print(f"Saved local poster for '{title}' at: {filepath}")

create_poster("The Matrix", "matrix.jpg", (11, 12, 16), (0, 255, 65))
create_poster("Inception", "inception.jpg", (15, 23, 42), (124, 58, 237))
create_poster("The Conjuring", "conjuring.jpg", (28, 25, 23), (120, 113, 108))
create_poster("Dark Knight", "dark_knight.jpg", (15, 23, 42), (71, 85, 105))
create_poster("Spirited Away", "spirited_away.jpg", (254, 110, 10), (254, 215, 170))
