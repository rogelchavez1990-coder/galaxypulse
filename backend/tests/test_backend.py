import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from app.fota_service import parse_fota_xml, map_one_ui, extract_changelog_bullets
from app.community_service import analyze_post_sentiment


class TestGalaxyPulseBackend(unittest.TestCase):
    def test_parse_fota_xml(self):
        sample_xml = '''<?xml version="1.0" encoding="UTF-8"?>
        <versioninfo>
            <firmware>
                <version>
                    <latest o="16">S938BXXU2BYK2/S938BOXM2BYK2/S938BXXU2BYK2</latest>
                </version>
            </firmware>
        </versioninfo>'''
        pda, android_ver = parse_fota_xml(sample_xml)
        self.assertEqual(pda, "S938BXXU2BYK2")
        self.assertEqual(android_ver, "16")
        self.assertEqual(map_one_ui(android_ver), "One UI 8.0")

    def test_extract_changelog_bullets(self):
        html = "<html><body><ul><li>Overall stability of functions improved and security patch updated.</li></ul></body></html>"
        bullets = extract_changelog_bullets(html)
        self.assertTrue(len(bullets) >= 1)
        self.assertIn("stability", bullets[0].lower())

    def test_sentiment_analysis(self):
        label_pos, score_pos = analyze_post_sentiment("Super smooth animations and much better battery life!")
        self.assertEqual(label_pos, "Positivo")
        self.assertGreaterEqual(score_pos, 80)

        label_neg, score_neg = analyze_post_sentiment("Heavy battery drain and overheat lag bug after update")
        self.assertEqual(label_neg, "Alerta")
        self.assertLess(score_neg, 70)


if __name__ == "__main__":
    unittest.main()
