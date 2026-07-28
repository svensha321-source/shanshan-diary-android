import argparse
from pathlib import Path

from PIL import Image


OUTPUT_DIR = (
    Path(__file__).resolve().parents[1]
    / "app"
    / "src"
    / "main"
    / "res"
    / "drawable-nodpi"
)

WEEKLY_SOURCES = {
    1: "call_6XQ1dXWwiBj14N5kXXXRRXxL.png",
    2: "exec-2cdd5dd1-b352-4a76-a3d4-34e91a2f8a4a.png",
    3: "exec-aec85ca3-3428-40c9-829d-620c4ebb7f33.png",
    4: "exec-b92e2a53-a8b6-4ef8-947c-2f8791191e5f.png",
    5: "exec-ae071a30-0f3b-405b-9616-52a6d3c458a2.png",
    6: "exec-d088dc19-b1e5-4107-9243-8b3a8f13ae00.png",
    7: "exec-f48823fe-a803-40c8-a80c-554da6625d60.png",
    8: "exec-8e077d1d-eea3-44a6-a8af-868c7038a936.png",
    9: "exec-363af771-9aae-4156-8a51-cb6c8aabd93e.png",
    10: "exec-f703dcac-5691-4d06-b7f3-462453bbcfaf.png",
    11: "exec-12a67b0f-245e-405a-ba9e-3258bb31f572.png",
    12: "exec-0c1f7656-d71e-4f85-9f0d-fdf45c5673f1.png",
    13: "exec-10be5b8b-0009-4f49-96ae-da75ce91541e.png",
    14: "exec-4d0f931e-2293-49a2-ad27-6d9af418537c.png",
    15: "exec-8a6fec3f-2a92-4f62-8725-f8440930d9f9.png",
    16: "exec-12855fd0-9efe-4a91-8615-47104d0fba40.png",
    17: "exec-a17a859d-ebbe-4b43-853b-e799b80a05ea.png",
    18: "exec-65daeabb-58df-4c2a-b9ca-044707452e2e.png",
    19: "exec-1668bd09-6a8c-4d2e-9fd5-4cdf0ac9fdb0.png",
    20: "exec-0d51deaa-54df-497e-9cfb-97f3804dfd19.png",
    21: "exec-68d3f6c0-4d66-4bcc-939c-96a2289e66db.png",
    22: "exec-03159602-8f54-4a3a-b8fd-dc82a80ede1a.png",
    23: "exec-7f9a5b8b-374f-4c68-9ceb-4da1206dfc9e.png",
    24: "exec-1f257cbe-f44c-4649-8fa9-2f89c03385a3.png",
    25: "exec-a5560a19-6561-4150-af0b-213eaf099df4.png",
    26: "exec-bc49b929-e69c-4201-ab2e-82a3963e3032.png",
    27: "exec-c84c67e7-38ee-4ef7-b60a-31aa9b544a67.png",
    28: "exec-bc4e1b79-86df-4676-a481-7804816c1ea5.png",
    29: "exec-88325c6b-09e5-44c0-9c8b-7fdc7158d5ee.png",
    30: "exec-d3c84037-cb8f-4532-9116-78a7ece575b9.png",
    31: "exec-6bae8caf-5af3-4e6d-b8b5-27173042dc70.png",
    32: "exec-7d3748be-08ab-468a-9b81-5f17dd244fd6.png",
    33: "exec-8ce9e0f2-7545-4b7a-9d9b-e7d276c986f5.png",
    34: "exec-84b5c4dc-ae63-459e-8dee-3b9fe91ed174.png",
    35: "exec-501d955f-8b73-4f6e-8e05-9d6bd71bd90d.png",
    36: "exec-56da50b7-2c50-411b-85a1-654543a2ba3e.png",
    37: "exec-2380c583-632f-4536-8470-e9068e3a9997.png",
    38: "exec-f05ddc08-a4cd-4ba6-bfd0-8e59b952b60d.png",
    39: "exec-18dedf39-366d-4864-ac06-4014653d8a8e.png",
    40: "exec-ac93b237-2da5-4c50-b94d-79c8c099c791.png",
}


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Convert the original generated pregnancy-week images to Android WebP resources."
    )
    parser.add_argument(
        "--source-dir",
        required=True,
        type=Path,
        help="Directory containing the 40 original PNG files listed in WEEKLY_SOURCES.",
    )
    return parser.parse_args()


def main() -> None:
    source_dir = parse_args().source_dir.expanduser().resolve()
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    missing = [
        source_dir / filename
        for filename in WEEKLY_SOURCES.values()
        if not (source_dir / filename).is_file()
    ]
    if missing:
        raise FileNotFoundError(f"Missing generated source images: {missing}")

    for week, filename in WEEKLY_SOURCES.items():
        source = source_dir / filename
        target = OUTPUT_DIR / f"fetus_week_{week:02d}.webp"
        with Image.open(source) as image:
            image = image.convert("RGB")
            image = image.resize((768, 768), Image.Resampling.LANCZOS)
            image.save(target, "WEBP", quality=88, method=6)
        print(f"week {week:02d}: {target.name} ({target.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
