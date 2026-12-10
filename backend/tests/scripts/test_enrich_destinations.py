from scripts.enrich_destinations import derive_seasons, format_poi_note


def test_derive_seasons_separates_winter_snow_from_monsoon():
    # High-altitude Himalayan pattern: heavy Jan/Feb snow, dry May/Sep/Oct, light Jul/Aug
    precip = {
        1: 110.0,
        2: 95.0,
        3: 80.0,
        4: 55.0,
        5: 35.0,
        6: 30.0,
        7: 45.0,
        8: 40.0,
        9: 25.0,
        10: 20.0,
        11: 30.0,
        12: 75.0,
    }
    temp = {
        1: -8.0,
        2: -6.0,
        3: -1.0,
        4: 4.5,
        5: 10.5,
        6: 15.0,
        7: 18.0,
        8: 17.5,
        9: 13.0,
        10: 6.0,
        11: 0.0,
        12: -5.0,
    }
    best, monsoon, winter = derive_seasons(precip, temp)
    assert 1 not in monsoon and 2 not in monsoon and 12 not in monsoon
    assert monsoon == []
    assert 1 in winter and 12 in winter
    assert 6 in best and 7 in best and 8 in best and 9 in best


def test_derive_seasons_tropical_monsoon():
    precip = {
        1: 10.0,
        2: 8.0,
        3: 15.0,
        4: 40.0,
        5: 220.0,
        6: 480.0,
        7: 450.0,
        8: 310.0,
        9: 230.0,
        10: 150.0,
        11: 60.0,
        12: 20.0,
    }
    temp = {m: 28.0 for m in range(1, 13)}
    best, monsoon, winter = derive_seasons(precip, temp)
    assert monsoon == [5, 6, 7, 8, 9]
    assert winter == []
    assert best == [1, 2, 3, 4, 11, 12]


def test_format_poi_note_handles_found_empty_and_unavailable():
    assert "2 ATM(s)" in format_poi_note("atm", 2, "Tawang town")
    assert "None mapped" in format_poi_note("fuel", 0, "Agatti Island")
    assert "Unknown near" in format_poi_note("hospital", None, "Chitkul village")
