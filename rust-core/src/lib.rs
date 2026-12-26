use jni::{
    objects::{JObject, JString},
    sys::jintArray,
    JNIEnv,
};
use std::panic::{catch_unwind, AssertUnwindSafe};

fn matches(rows: &str, query: &str) -> Vec<i32> {
    let q = query.to_lowercase();
    let terms: Vec<_> = q.split_whitespace().collect();
    rows.split('\n')
        .enumerate()
        .filter_map(|(i, line)| {
            let title = line.to_lowercase();
            terms.iter().all(|w| title.contains(w)).then_some(i as i32)
        })
        .collect()
}
#[no_mangle]
pub extern "system" fn Java_id_lumitube_Index_search(
    mut env: JNIEnv,
    _obj: JObject,
    rows: JString,
    query: JString,
) -> jintArray {
    catch_unwind(AssertUnwindSafe(|| {
        let data: String = env.get_string(&rows).ok()?.into();
        let key: String = env.get_string(&query).ok()?.into();
        let found = matches(&data, &key);
        let arr = env.new_int_array(found.len() as i32).ok()?;
        env.set_int_array_region(&arr, 0, &found).ok()?;
        Some(arr.into_raw())
    }))
    .ok()
    .flatten()
    .unwrap_or(std::ptr::null_mut())
}
#[test]
fn multi() {
    assert_eq!(
        matches("Bulan biru\nAir\nBIRU laut BULAN", "biru bulan"),
        vec![0, 2]
    );
}
#[test]
fn unicode() {
    assert_eq!(matches("Étoile\n月", "é"), vec![0]);
}
#[test]
fn absent() {
    assert!(matches("ABC", "xyz").is_empty());
}
