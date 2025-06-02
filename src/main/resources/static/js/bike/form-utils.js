import {COMPONENTS} from "./constants.js";

export function getValue(id) {
    const el = document.getElementById(id);
    return el ? el.value.trim() : '';
}

export function getFloat(id) {
    const val = parseFloat(getValue(id));
    return isNaN(val) ? 0 : val;
}

export function getInt(id) {
    const val = parseInt(getValue(id));
    return isNaN(val) ? 0 : val;
}

export function getRatingLabel(value) {
    switch (String(value)) {
        case '0': return "- (Very Bad)";
        case '1': return "- (Bad)";
        case '2': return "**** (Neutral)";
        case '3': return "+ (Good)";
        case '4': return "++ (Very Good)";
        case '5': return "n.v.t (Not Applicable)";
        default:  return "Unknown";
    }
}

export function buildBikeData(customerId) {
    return {
        brand: getValue("bikeBrand"),
        motorType: getValue("motorType"),
        description: getValue("visualInspection"),
        customerId,
        batteryCapacity: getFloat("batteryCapacity"),
        maxSupport: getFloat("maxSupport"),
        enginePowerMax: getFloat("enginePowerMax"),
        enginePowerNominal: getFloat("enginePowerNominal"),
        engineTorque: getFloat("engineTorque"),
        vibrMin: getFloat("vibrMin"),
        vibrMax: getFloat("vibrMax"),
        inspectionResults: {
            lightning: getInt("lightningRating"),
            brake: getInt("brakeRating"),
            tireQuality: getInt("tireRating")
        }
    };
}
export function getComponentStatuses() {
    const statuses = [];
    COMPONENTS.forEach(comp => {
        const radios = document.getElementsByName(comp);
        radios.forEach(radio => {
            if (radio.checked) {
                statuses.push({
                    componentName: comp,
                    status: radio.value
                });
            }
        });
    });
    return statuses;
}


