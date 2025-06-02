import { createComparisonHandler } from './select-test.js';

const handler = createComparisonHandler("compareButton", "/customers/compare-tests");
window.toggleSelection = handler.toggleSelection;
window.compareExecutions = handler.compareExecutions;
