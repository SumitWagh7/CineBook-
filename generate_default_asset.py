import os
import subprocess
import sys

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    print("Installing Pillow library...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "Pillow"])
    from PIL import Image, ImageDraw, ImageFont

def create_default_poster():
    width, height = 600, 900

    image = Image.new("RGB", (width, height))
    draw = ImageDraw.Draw(image)

    start_color = (15, 23, 42)
    end_color = (71, 85, 105)
    for y in range(height):
        r = int(start_color[0] + (end_color[0] - start_color[0]) * (y / height))
        g = int(start_color[1] + (end_color[1] - start_color[1]) * (y / height))
        b = int(start_color[2] + (end_color[2] - start_color[2]) * (y / height))
        draw.line([(0, y), (width, y)], fill=(r, g, b))

    draw.rectangle([30, 30, width-30, height-30], outline=(255, 255, 255, 40), width=4)
    draw.rectangle([45, 45, width-45, height-45], outline=(255, 44, 85, 60), width=2)

    font = ImageFont.load_default()

    text_img = Image.new('RGBA', (300, 30), (0,0,0,0))
    text_draw = ImageDraw.Draw(text_img)
    text_draw.text((10, 10), "AI MOVIE SYSTEM", fill=(255, 255, 255, 160), font=font)
    scaled_header = text_img.resize((250, 20), Image.Resampling.NEAREST)
    image.paste(scaled_header, ((width - scaled_header.width) // 2, 80), scaled_header)

    lines = ["NO POSTER", "AVAILABLE"]
    y_text = height // 2.5
    for line in lines:
        text_img = Image.new('RGBA', (300, 50), (0,0,0,0))
        text_draw = ImageDraw.Draw(text_img)
        text_draw.text((10, 10), line, fill=(255, 44, 85, 220), font=font)
        scaled_text = text_img.resize((len(line) * 28, 50), Image.Resampling.NEAREST)
        image.paste(scaled_text, ((width - scaled_text.width) // 2, int(y_text)), scaled_text)
        y_text += 65

    details = "POSTER PREVIEW UNAVAILABLE"
    text_img = Image.new('RGBA', (300, 30), (0,0,0,0))
    text_draw = ImageDraw.Draw(text_img)
    text_draw.text((10, 10), details, fill=(255, 255, 255, 100), font=font)
    scaled_details = text_img.resize((300, 20), Image.Resampling.NEAREST)
    image.paste(scaled_details, ((width - scaled_details.width) // 2, height - 100), scaled_details)

    output_dir = "d:/Movie Bookking project/frontend/src/assets/"
    if not os.path.exists(output_dir):
        os.makedirs(output_dir)

    filepath = os.path.join(output_dir, "default-movie.jpg")
    image.save(filepath, "JPEG")
    print(f"Saved default fallback poster at: {filepath}")

create_default_poster()
